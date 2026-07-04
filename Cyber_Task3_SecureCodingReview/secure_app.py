"""
secure_app.py
-------------
Secure version of vulnerable_app.py with all vulnerabilities remediated.
Each fix is labelled with the corresponding VULN-XX from the audit report.
"""

import sqlite3
import os
import json
import subprocess
import hashlib
import hmac
import logging
import secrets
import re
from pathlib import Path

# ------------------------------------------------------------------ #
# FIX-01: No hardcoded credentials — load from environment variables
# ------------------------------------------------------------------ #
DB_PASSWORD = os.environ.get("DB_PASSWORD")
SECRET_KEY  = os.environ.get("SECRET_KEY")
API_KEY     = os.environ.get("API_KEY")

if not all([DB_PASSWORD, SECRET_KEY, API_KEY]):
    raise EnvironmentError(
        "Required environment variables are not set. "
        "Please set DB_PASSWORD, SECRET_KEY, and API_KEY."
    )

# ------------------------------------------------------------------ #
# Setup — logging should NEVER include sensitive data
# ------------------------------------------------------------------ #
logging.basicConfig(level=logging.INFO)   # FIX-06: INFO not DEBUG in production
logger = logging.getLogger(__name__)


def get_db():
    conn = sqlite3.connect("users.db")
    conn.execute("""CREATE TABLE IF NOT EXISTS users
                    (id INTEGER PRIMARY KEY, username TEXT, password TEXT, role TEXT)""")
    conn.commit()
    return conn


# ------------------------------------------------------------------ #
# FIX-02: Parameterised queries prevent SQL injection
# ------------------------------------------------------------------ #
def login(username: str, password: str):
    conn = get_db()
    # Parameterised query — user input is NEVER concatenated
    cursor = conn.execute(
        "SELECT * FROM users WHERE username = ?",
        (username,)
    )
    user = cursor.fetchone()
    if user is None:
        return None

    stored_hash = user[2]
    # FIX-03: Use constant-time comparison to prevent timing attacks
    if _verify_password(password, stored_hash):
        logger.info("Successful login for user: %s", username)  # no password logged
        return user
    return None


# ------------------------------------------------------------------ #
# FIX-03: Strong password hashing with bcrypt-style (pbkdf2 + salt)
# ------------------------------------------------------------------ #
def hash_password(password: str) -> str:
    salt = secrets.token_hex(32)
    key  = hashlib.pbkdf2_hmac(
        "sha256",
        password.encode("utf-8"),
        salt.encode("utf-8"),
        iterations=260_000      # OWASP recommended minimum (2024)
    )
    return f"{salt}${key.hex()}"


def _verify_password(password: str, stored: str) -> bool:
    try:
        salt, key_hex = stored.split("$")
        key = hashlib.pbkdf2_hmac(
            "sha256",
            password.encode("utf-8"),
            salt.encode("utf-8"),
            iterations=260_000
        )
        return hmac.compare_digest(key.hex(), key_hex)
    except Exception:
        return False


def register_user(username: str, password: str, role: str = "user"):
    if not re.match(r"^[a-zA-Z0-9_]{3,32}$", username):
        raise ValueError("Invalid username format.")
    conn = get_db()
    hashed = hash_password(password)
    # FIX-02: Parameterised query
    conn.execute(
        "INSERT INTO users VALUES (NULL, ?, ?, ?)",
        (username, hashed, role)
    )
    conn.commit()


# ------------------------------------------------------------------ #
# FIX-04: No shell command built from user input
# Use subprocess with a list and shell=False
# ------------------------------------------------------------------ #
ALLOWED_HOSTS_PATTERN = re.compile(r"^[a-zA-Z0-9.\-]+$")

def ping_host(hostname: str):
    if not ALLOWED_HOSTS_PATTERN.match(hostname):
        raise ValueError("Invalid hostname.")
    # shell=False + list args — no injection possible
    result = subprocess.run(
        ["ping", "-c", "1", hostname],
        shell=False,
        capture_output=True,
        timeout=5
    )
    return result.returncode


# ------------------------------------------------------------------ #
# FIX-05: Replace pickle with JSON for session serialisation
# JSON cannot execute arbitrary code on deserialisation
# ------------------------------------------------------------------ #
def load_user_session(session_data: str) -> dict:
    try:
        return json.loads(session_data)
    except json.JSONDecodeError:
        raise ValueError("Invalid session data.")


def save_user_session(user_obj: dict) -> str:
    if not isinstance(user_obj, dict):
        raise TypeError("Session must be a dictionary.")
    return json.dumps(user_obj)


# ------------------------------------------------------------------ #
# FIX-07: Path traversal prevented by resolving and validating path
# ------------------------------------------------------------------ #
BASE_UPLOAD_DIR = Path("/app/uploads").resolve()

def read_user_file(filename: str) -> str:
    # Resolve full path and verify it stays inside the base directory
    safe_path = (BASE_UPLOAD_DIR / filename).resolve()
    if not str(safe_path).startswith(str(BASE_UPLOAD_DIR)):
        raise PermissionError("Access denied: path traversal detected.")
    with open(safe_path, "r") as f:
        return f.read()


# ------------------------------------------------------------------ #
# FIX-08: Generic error messages — no internal details exposed
# ------------------------------------------------------------------ #
def get_user_data(user_id: int):
    try:
        if not isinstance(user_id, int):
            raise ValueError("Invalid user ID.")
        conn = get_db()
        cursor = conn.execute(
            "SELECT id, username, role FROM users WHERE id = ?",  # no password column
            (user_id,)
        )
        return cursor.fetchone()
    except Exception:
        logger.exception("Error in get_user_data for id=%s", user_id)  # logged server-side only
        return None   # generic response to caller


# ------------------------------------------------------------------ #
# FIX-09: subprocess with list + shell=False, no user input in command
# ------------------------------------------------------------------ #
ALLOWED_REPORTS = {"daily", "weekly", "monthly"}

def run_report(report_name: str) -> bytes:
    if report_name not in ALLOWED_REPORTS:
        raise ValueError(f"Unknown report: {report_name}")
    output = subprocess.check_output(
        ["./generate_report.sh", report_name],
        shell=False
    )
    return output


# ------------------------------------------------------------------ #
# FIX-10: Use secrets module for cryptographically secure tokens
# ------------------------------------------------------------------ #
def generate_reset_token() -> str:
    return secrets.token_urlsafe(32)   # 256-bit entropy, URL-safe


# ------------------------------------------------------------------ #
# Main demo
# ------------------------------------------------------------------ #
if __name__ == "__main__":
    register_user("alice", "StrongP@ssw0rd!")
    user = login("alice", "StrongP@ssw0rd!")
    print("Logged in:", user[0] if user else "Failed")
    token = generate_reset_token()
    print("Reset token:", token)
