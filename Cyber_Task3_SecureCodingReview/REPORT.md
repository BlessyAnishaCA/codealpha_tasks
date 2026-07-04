# Secure Code Review — Audit Report
**CodeAlpha Cybersecurity Internship | Task 3**

| Field | Details |
|---|---|
| **Target File** | `vulnerable_app.py` |
| **Language** | Python 3.x |
| **Audit Method** | Static Analysis (regex + AST) + Manual Inspection |
| **Tool Used** | `scanner.py` (custom-built) |
| **Total Findings** | 10 vulnerabilities across 8 categories |
| **Risk Rating** | 🔴 CRITICAL |

---

## Executive Summary

A security audit was performed on `vulnerable_app.py`, a Python application
simulating a user authentication and file management system. The audit
combined automated static analysis using a custom-built scanner (`scanner.py`)
with manual code inspection.

**10 vulnerabilities** were identified including 4 Critical-severity issues
that could allow complete system compromise. All findings have been remediated
in `secure_app.py`.

---

## Severity Summary

| Severity | Count | Impact |
|---|---|---|
| 🔴 CRITICAL | 4 | Full system/database compromise |
| 🟠 HIGH | 2 | Credential theft, account takeover |
| 🟡 MEDIUM | 2 | Data exposure, information leakage |
| 🔵 LOW | 2 | Best practice violations |
| **Total** | **10** | |

---

## Findings

---

### VULN-01 — Hardcoded Credentials
**Severity:** 🔴 CRITICAL | **Lines:** 20–22

**Vulnerable Code:**
```python
DB_PASSWORD = "admin123"
SECRET_KEY  = "supersecretkey_donotshare"
API_KEY     = "sk-abc123xyz789"
```

**Description:**
Credentials hardcoded in source code are exposed to anyone with access to the
codebase, repository history, or compiled files. Even after removal, they
remain visible in git history permanently.

**Remediation:**
```python
# Load from environment variables instead
DB_PASSWORD = os.environ.get("DB_PASSWORD")
SECRET_KEY  = os.environ.get("SECRET_KEY")
API_KEY     = os.environ.get("API_KEY")
```
Store secrets in `.env` files (excluded via `.gitignore`) or a secrets manager.

---

### VULN-02 — SQL Injection
**Severity:** 🔴 CRITICAL | **Line:** 44

**Vulnerable Code:**
```python
query = "SELECT * FROM users WHERE username='" + username + "' AND password='" + password + "'"
conn.execute(query)
```

**Attack Example:**
Input username: `admin' --`
Resulting query: `SELECT * FROM users WHERE username='admin' --' AND password='...'`
The `--` comments out the password check → attacker logs in as admin with no password.

**Remediation:**
```python
# Parameterised query — input is NEVER part of the SQL string
cursor = conn.execute(
    "SELECT * FROM users WHERE username = ?",
    (username,)
)
```

---

### VULN-03 — Weak Password Hashing (MD5, No Salt)
**Severity:** 🟠 HIGH | **Line:** 56

**Vulnerable Code:**
```python
return hashlib.md5(password.encode()).hexdigest()
```

**Description:**
MD5 is cryptographically broken. Identical passwords produce identical hashes
(no salt), enabling rainbow table attacks. MD5 hashes can be cracked in
milliseconds on modern hardware.

**Remediation:**
```python
salt = secrets.token_hex(32)
key  = hashlib.pbkdf2_hmac("sha256", password.encode(), salt.encode(), iterations=260_000)
return f"{salt}${key.hex()}"
```

---

### VULN-04 — Command Injection
**Severity:** 🔴 CRITICAL | **Line:** 67

**Vulnerable Code:**
```python
cmd = "ping -c 1 " + hostname
result = os.system(cmd)
```

**Attack Example:**
Input hostname: `google.com; rm -rf /`
Executed command: `ping -c 1 google.com; rm -rf /`
The second command deletes all files on the server.

**Remediation:**
```python
ALLOWED = re.compile(r"^[a-zA-Z0-9.\-]+$")
if not ALLOWED.match(hostname):
    raise ValueError("Invalid hostname.")
subprocess.run(["ping", "-c", "1", hostname], shell=False, timeout=5)
```

---

### VULN-05 — Insecure Deserialization
**Severity:** 🔴 CRITICAL | **Line:** 83

**Vulnerable Code:**
```python
user = pickle.loads(session_data)   # session_data from untrusted input
```

**Description:**
`pickle.loads()` on attacker-controlled data executes arbitrary Python code
during deserialization, enabling Remote Code Execution (RCE).

**Remediation:**
```python
# Use JSON — cannot execute code during parsing
user = json.loads(session_data)
```

---

### VULN-06 — Sensitive Data in Logs
**Severity:** 🟡 MEDIUM | **Line:** 46

**Vulnerable Code:**
```python
logger.debug(f"Executing query: {query}")   # query contains raw password
```

**Description:**
Raw SQL queries containing passwords or tokens are written to log files.
Log files are often stored unencrypted and accessible to insiders or attackers.

**Remediation:**
```python
logger.info("Login attempt for user: %s", username)   # log ID only, not query
```

---

### VULN-07 — Path Traversal
**Severity:** 🟠 HIGH | **Line:** 96

**Vulnerable Code:**
```python
filepath = base_dir + filename   # no sanitisation
with open(filepath, "r") as f:
    return f.read()
```

**Attack Example:**
Input filename: `../../etc/passwd`
Resolved path: `/app/uploads/../../etc/passwd` → `/etc/passwd`
The attacker reads the system password file.

**Remediation:**
```python
safe_path = (Path("/app/uploads") / filename).resolve()
if not str(safe_path).startswith("/app/uploads"):
    raise PermissionError("Path traversal detected.")
```

---

### VULN-08 — Sensitive Error Information Exposure
**Severity:** 🟡 MEDIUM | **Line:** 112

**Vulnerable Code:**
```python
except Exception as e:
    return str(e)   # raw error sent to caller
```

**Description:**
Raw exception messages reveal database schema, file paths, and internal system
details. Attackers use this for reconnaissance before a larger attack.

**Remediation:**
```python
except Exception:
    logger.exception("Error in get_user_data")   # logged server-side only
    return None   # generic response to caller
```

---

### VULN-09 — Subprocess Shell Injection
**Severity:** 🔴 CRITICAL | **Line:** 122

**Vulnerable Code:**
```python
subprocess.check_output("generate_report.sh " + report_name, shell=True)
```

**Description:**
`shell=True` passes the command to `/bin/sh`. Any shell metacharacters in
`report_name` (`;`, `|`, `$()`) can inject additional commands.

**Remediation:**
```python
ALLOWED = {"daily", "weekly", "monthly"}
if report_name not in ALLOWED:
    raise ValueError("Invalid report.")
subprocess.check_output(["./generate_report.sh", report_name], shell=False)
```

---

### VULN-10 — Insecure Randomness for Security Tokens
**Severity:** 🟠 HIGH | **Line:** 133

**Vulnerable Code:**
```python
return str(random.randint(100000, 999999))   # only 900,000 possibilities
```

**Description:**
`random` uses a Mersenne Twister PRNG seeded from the system clock. An
attacker can predict the token by observing a few outputs. A 6-digit numeric
token also has only 900,000 possibilities — brute-forceable in seconds.

**Remediation:**
```python
return secrets.token_urlsafe(32)   # 256-bit entropy, cryptographically secure
```

---

## Tools Used

| Tool | Purpose |
|---|---|
| `scanner.py` (custom) | Automated static analysis — regex + AST pattern matching |
| Manual code review | Logic flaws, context-aware vulnerabilities |
| Python `ast` module | Abstract Syntax Tree analysis for structural patterns |

---

## Secure Coding Best Practices

1. **Never hardcode secrets** — use environment variables or a secrets manager
2. **Always use parameterised queries** — no string concatenation in SQL
3. **Hash passwords with a slow algorithm** — pbkdf2, bcrypt, or argon2
4. **Validate all input** — whitelist known-good values, reject everything else
5. **Never use `shell=True`** — always pass subprocess arguments as a list
6. **Use `secrets` for tokens** — never `random` for security-sensitive values
7. **Fail safely** — log errors server-side, return generic messages to users
8. **Validate file paths** — resolve and check against a safe base directory
9. **Avoid pickle for untrusted data** — use JSON instead
10. **Principle of Least Privilege** — only expose data the caller actually needs

---

## Files in This Submission

| File | Description |
|---|---|
| `vulnerable_app.py` | Original app with 10 intentional vulnerabilities |
| `secure_app.py` | Fully remediated version of the same app |
| `scanner.py` | Custom static analysis tool |
| `REPORT.md` | This audit report |

---

*Prepared as part of CodeAlpha Cybersecurity Internship — Task 3: Secure Coding Review*
