"""
scanner.py — CodeAlpha Secure Code Scanner
-------------------------------------------
A static analysis tool that scans Python source files for common
security vulnerabilities using pattern matching and AST analysis.

Usage:
    python scanner.py vulnerable_app.py
    python scanner.py secure_app.py
    python scanner.py <any_python_file.py>
"""

import re
import ast
import sys
import os
from dataclasses import dataclass, field
from typing import List


# ══════════════════════════════════════════════════════════════════════
# DATA STRUCTURES
# ══════════════════════════════════════════════════════════════════════

SEVERITY_COLOR = {
    "CRITICAL": "\033[91m",   # bright red
    "HIGH":     "\033[31m",   # red
    "MEDIUM":   "\033[33m",   # yellow
    "LOW":      "\033[36m",   # cyan
    "INFO":     "\033[37m",   # white
}
RESET = "\033[0m"
BOLD  = "\033[1m"
GREEN = "\033[92m"


@dataclass
class Finding:
    vuln_id:    str
    severity:   str
    title:      str
    line:       int
    code:       str
    description: str
    remediation: str


@dataclass
class ScanResult:
    filename:  str
    findings:  List[Finding] = field(default_factory=list)

    def add(self, finding: Finding):
        self.findings.append(finding)

    @property
    def critical_count(self): return sum(1 for f in self.findings if f.severity == "CRITICAL")
    @property
    def high_count(self):     return sum(1 for f in self.findings if f.severity == "HIGH")
    @property
    def medium_count(self):   return sum(1 for f in self.findings if f.severity == "MEDIUM")
    @property
    def low_count(self):      return sum(1 for f in self.findings if f.severity == "LOW")


# ══════════════════════════════════════════════════════════════════════
# REGEX-BASED CHECKS
# ══════════════════════════════════════════════════════════════════════

REGEX_RULES = [
    {
        "id": "VULN-01",
        "severity": "CRITICAL",
        "title": "Hardcoded Credentials",
        "pattern": re.compile(
            r'(password|passwd|secret|api_key|token|key)\s*=\s*["\'][^"\']{4,}["\']',
            re.IGNORECASE
        ),
        "description": (
            "Hardcoded secrets in source code can be extracted by anyone with "
            "access to the codebase, version history, or compiled binaries."
        ),
        "remediation": (
            "Store secrets in environment variables (os.environ.get) or a secrets "
            "manager. Never commit credentials to version control."
        ),
    },
    {
        "id": "VULN-02",
        "severity": "CRITICAL",
        "title": "SQL Injection — String Concatenation",
        "pattern": re.compile(
            r'(execute|cursor\.execute)\s*\(\s*[f"\'](SELECT|INSERT|UPDATE|DELETE)',
            re.IGNORECASE
        ),
        "description": (
            "Constructing SQL queries by string concatenation or f-strings allows "
            "attackers to inject malicious SQL, bypassing authentication or "
            "extracting/destroying the entire database."
        ),
        "remediation": (
            "Always use parameterised queries: conn.execute('SELECT * FROM t WHERE x=?', (val,))"
        ),
    },
    {
        "id": "VULN-03",
        "severity": "HIGH",
        "title": "Weak Hashing Algorithm (MD5/SHA1)",
        "pattern": re.compile(r'hashlib\.(md5|sha1)\s*\(', re.IGNORECASE),
        "description": (
            "MD5 and SHA1 are cryptographically broken. Password hashes can be "
            "cracked in seconds using precomputed rainbow tables."
        ),
        "remediation": (
            "Use hashlib.pbkdf2_hmac('sha256', ..., iterations=260000) with a "
            "random salt, or the bcrypt/argon2 libraries."
        ),
    },
    {
        "id": "VULN-04",
        "severity": "CRITICAL",
        "title": "Command Injection — os.system with Concatenation",
        "pattern": re.compile(r'os\.system\s*\(\s*[^)]*\+', re.IGNORECASE),
        "description": (
            "Passing user-controlled input to os.system() allows attackers to "
            "execute arbitrary shell commands on the server."
        ),
        "remediation": (
            "Use subprocess.run(['cmd', arg], shell=False) with a list of arguments. "
            "Validate input against a strict allowlist before use."
        ),
    },
    {
        "id": "VULN-05",
        "severity": "CRITICAL",
        "title": "Insecure Deserialization (pickle.loads)",
        "pattern": re.compile(r'pickle\.loads\s*\(', re.IGNORECASE),
        "description": (
            "pickle.loads() on untrusted data can execute arbitrary Python code "
            "during deserialization, leading to remote code execution."
        ),
        "remediation": (
            "Replace pickle with json.loads() for session data. Never deserialize "
            "untrusted data with pickle, marshal, or shelve."
        ),
    },
    {
        "id": "VULN-06",
        "severity": "MEDIUM",
        "title": "Sensitive Data in Logs",
        "pattern": re.compile(
            r'log(ger|ging)\.(debug|info)\s*\(.*?(password|passwd|token|secret|query\s*=)',
            re.IGNORECASE
        ),
        "description": (
            "Logging passwords, tokens, or raw SQL queries exposes sensitive data "
            "in log files which may be accessible to attackers or insiders."
        ),
        "remediation": (
            "Never log passwords, tokens, or SQL queries. Log only non-sensitive "
            "identifiers (user IDs, timestamps). Set production logging to INFO+."
        ),
    },
    {
        "id": "VULN-09",
        "severity": "CRITICAL",
        "title": "Subprocess Shell Injection (shell=True)",
        "pattern": re.compile(r'subprocess\.(run|call|check_output)\s*\([^)]*shell\s*=\s*True'),
        "description": (
            "Using shell=True with subprocess passes the command to the system "
            "shell, enabling shell injection if any part is user-controlled."
        ),
        "remediation": (
            "Use shell=False (default) and pass arguments as a list: "
            "subprocess.run(['cmd', 'arg1'], shell=False)"
        ),
    },
    {
        "id": "VULN-10",
        "severity": "HIGH",
        "title": "Insecure Random for Security Tokens",
        "pattern": re.compile(r'random\.(randint|random|choice|uniform)\s*\('),
        "description": (
            "The random module uses a predictable PRNG. Tokens generated with it "
            "can be predicted by attackers, enabling account takeover."
        ),
        "remediation": (
            "Use the secrets module for all security-sensitive randomness: "
            "secrets.token_urlsafe(32) or secrets.randbelow(n)."
        ),
    },
]


# ══════════════════════════════════════════════════════════════════════
# AST-BASED CHECKS
# ══════════════════════════════════════════════════════════════════════

def ast_check_path_traversal(source: str, lines: List[str]) -> List[Finding]:
    """Detect file open() calls where the path is built by concatenation."""
    findings = []
    try:
        tree = ast.parse(source)
    except SyntaxError:
        return findings

    for node in ast.walk(tree):
        if isinstance(node, ast.Call):
            func = node.func
            name = ""
            if isinstance(func, ast.Name):
                name = func.id
            elif isinstance(func, ast.Attribute):
                name = func.attr

            if name == "open" and node.args:
                first_arg = node.args[0]
                # Flag if first arg is a BinOp (string concatenation)
                if isinstance(first_arg, ast.BinOp) and isinstance(first_arg.op, ast.Add):
                    lineno = node.lineno
                    code   = lines[lineno - 1].strip() if lineno <= len(lines) else ""
                    findings.append(Finding(
                        vuln_id="VULN-07",
                        severity="HIGH",
                        title="Path Traversal — Unvalidated File Path",
                        line=lineno,
                        code=code,
                        description=(
                            "File path built by string concatenation with user input "
                            "allows directory traversal attacks (../../etc/passwd)."
                        ),
                        remediation=(
                            "Use pathlib.Path(base / user_input).resolve() and verify "
                            "the result starts with the intended base directory."
                        ),
                    ))
    return findings


def ast_check_error_exposure(source: str, lines: List[str]) -> List[Finding]:
    """Detect except blocks that return or print the raw exception."""
    findings = []
    try:
        tree = ast.parse(source)
    except SyntaxError:
        return findings

    for node in ast.walk(tree):
        if isinstance(node, ast.ExceptHandler):
            for child in ast.walk(node):
                if isinstance(child, ast.Return):
                    if isinstance(child.value, ast.Call):
                        func = child.value.func
                        if isinstance(func, ast.Name) and func.id == "str":
                            lineno = child.lineno
                            code   = lines[lineno - 1].strip() if lineno <= len(lines) else ""
                            findings.append(Finding(
                                vuln_id="VULN-08",
                                severity="MEDIUM",
                                title="Sensitive Error Information Exposure",
                                line=lineno,
                                code=code,
                                description=(
                                    "Returning raw exception messages to callers/users "
                                    "reveals internal paths, query strings, and system info "
                                    "that attackers can use for reconnaissance."
                                ),
                                remediation=(
                                    "Log the exception server-side (logger.exception) and "
                                    "return a generic error message to the caller."
                                ),
                            ))
    return findings


# ══════════════════════════════════════════════════════════════════════
# SCANNER ENGINE
# ══════════════════════════════════════════════════════════════════════

def scan_file(filepath: str) -> ScanResult:
    result = ScanResult(filename=filepath)

    if not os.path.exists(filepath):
        print(f"Error: file not found — {filepath}")
        sys.exit(1)

    with open(filepath, "r", encoding="utf-8", errors="replace") as f:
        source = f.read()

    lines = source.splitlines()

    # Regex checks
    for rule in REGEX_RULES:
        for i, line in enumerate(lines, start=1):
            stripped = line.strip()
            if stripped.startswith("#"):
                continue   # skip comments
            if rule["pattern"].search(line):
                result.add(Finding(
                    vuln_id=rule["id"],
                    severity=rule["severity"],
                    title=rule["title"],
                    line=i,
                    code=stripped[:120],
                    description=rule["description"],
                    remediation=rule["remediation"],
                ))

    # AST checks
    result.findings.extend(ast_check_path_traversal(source, lines))
    result.findings.extend(ast_check_error_exposure(source, lines))

    # Sort by line number
    result.findings.sort(key=lambda f: f.line)
    return result


# ══════════════════════════════════════════════════════════════════════
# REPORT PRINTER
# ══════════════════════════════════════════════════════════════════════

SEVERITY_ORDER = {"CRITICAL": 0, "HIGH": 1, "MEDIUM": 2, "LOW": 3, "INFO": 4}

def print_report(result: ScanResult):
    print()
    print(f"{BOLD}{'═'*70}{RESET}")
    print(f"{BOLD}  CodeAlpha Secure Code Scanner — Audit Report{RESET}")
    print(f"{'═'*70}")
    print(f"  File     : {result.filename}")
    print(f"  Findings : {len(result.findings)}")
    print(f"{'─'*70}")
    c = SEVERITY_COLOR
    print(
        f"  {c['CRITICAL']}{BOLD}CRITICAL{RESET}: {result.critical_count}  "
        f"{c['HIGH']}{BOLD}HIGH{RESET}: {result.high_count}  "
        f"{c['MEDIUM']}{BOLD}MEDIUM{RESET}: {result.medium_count}  "
        f"{c['LOW']}{BOLD}LOW{RESET}: {result.low_count}"
    )
    print(f"{'═'*70}\n")

    if not result.findings:
        print(f"{GREEN}{BOLD}  ✅  No vulnerabilities detected!{RESET}\n")
        return

    # Sort by severity then line number
    sorted_findings = sorted(
        result.findings,
        key=lambda f: (SEVERITY_ORDER.get(f.severity, 9), f.line)
    )

    for i, f in enumerate(sorted_findings, start=1):
        color = SEVERITY_COLOR.get(f.severity, "")
        print(f"{BOLD}[{i}] {f.vuln_id} — {f.title}{RESET}")
        print(f"    Severity : {color}{BOLD}{f.severity}{RESET}")
        print(f"    Line     : {f.line}")
        print(f"    Code     : {BOLD}{f.code}{RESET}")
        print(f"    Issue    : {f.description}")
        print(f"    Fix      : {GREEN}{f.remediation}{RESET}")
        print(f"{'─'*70}")

    print(f"\n{BOLD}Scan complete. Fix all CRITICAL and HIGH issues immediately.{RESET}\n")


# ══════════════════════════════════════════════════════════════════════
# ENTRY POINT
# ══════════════════════════════════════════════════════════════════════

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python scanner.py <python_file.py>")
        sys.exit(1)

    target = sys.argv[1]
    result = scan_file(target)
    print_report(result)

    # Exit code: 0 = clean, 1 = findings (useful for CI/CD pipelines)
    sys.exit(0 if not result.findings else 1)
