"""
vulnerable_app.py
-----------------
A sample Python web-like application intentionally written with
common security vulnerabilities for educational audit purposes.

DO NOT use this code in production.
"""

import sqlite3
import os
import pickle
import subprocess
import hashlib
import logging

# ------------------------------------------------------------------ #
# VULN-01: Hardcoded credentials
# ------------------------------------------------------------------ #
DB_PASSWORD = "admin123"
SECRET_KEY  = "supersecretkey_donotshare"
API_KEY     = "sk-abc123xyz789"

# ------------------------------------------------------------------ #
# Setup
# ------------------------------------------------------------------ #
logging.basicConfig(level=logging.DEBUG)
logger = logging.getLogger(__name__)

def get_db():
    conn = sqlite3.connect("users.db")
    conn.execute("""CREATE TABLE IF NOT EXISTS users
                    (id INTEGER PRIMARY KEY, username TEXT, password TEXT, role TEXT)""")
    conn.commit()
    return conn


# ------------------------------------------------------------------ #
# VULN-02: SQL Injection
# User input is directly concatenated into SQL query.
# ------------------------------------------------------------------ #
def login(username, password):
    conn = get_db()
    # Attacker can input: admin' --   to bypass password check
    query = "SELECT * FROM users WHERE username='" + username + "' AND password='" + password + "'"
    logger.debug(f"Executing query: {query}")   # VULN-06: logging sensitive data
    cursor = conn.execute(query)
    user = cursor.fetchone()
    return user


# ------------------------------------------------------------------ #
# VULN-03: Weak password hashing (MD5, no salt)
# ------------------------------------------------------------------ #
def hash_password(password):
    return hashlib.md5(password.encode()).hexdigest()


def register_user(username, password, role="user"):
    conn = get_db()
    hashed = hash_password(password)
    conn.execute(f"INSERT INTO users VALUES (NULL, '{username}', '{hashed}', '{role}')")
    conn.commit()


# ------------------------------------------------------------------ #
# VULN-04: Command Injection
# User input passed directly to shell command.
# ------------------------------------------------------------------ #
def ping_host(hostname):
    # Attacker can input: google.com; rm -rf /
    cmd = "ping -c 1 " + hostname
    result = os.system(cmd)
    return result


# ------------------------------------------------------------------ #
# VULN-05: Insecure Deserialization
# pickle.loads() on untrusted data allows arbitrary code execution.
# ------------------------------------------------------------------ #
def load_user_session(session_data):
    # Attacker-controlled session_data can execute any code
    user = pickle.loads(session_data)
    return user


def save_user_session(user_obj):
    return pickle.dumps(user_obj)


# ------------------------------------------------------------------ #
# VULN-07: Path Traversal
# User can read any file on the system with ../../etc/passwd
# ------------------------------------------------------------------ #
def read_user_file(filename):
    base_dir = "/app/uploads/"
    filepath = base_dir + filename      # no sanitisation
    with open(filepath, "r") as f:
        return f.read()


# ------------------------------------------------------------------ #
# VULN-08: Sensitive data exposure via error messages
# ------------------------------------------------------------------ #
def get_user_data(user_id):
    try:
        conn = get_db()
        cursor = conn.execute(f"SELECT * FROM users WHERE id={user_id}")
        return cursor.fetchone()
    except Exception as e:
        # Full stack trace returned to the caller / end user
        return str(e)


# ------------------------------------------------------------------ #
# VULN-09: Subprocess shell=True with user input
# ------------------------------------------------------------------ #
def run_report(report_name):
    output = subprocess.check_output(
        "generate_report.sh " + report_name,
        shell=True
    )
    return output


# ------------------------------------------------------------------ #
# VULN-10: Insecure random for security-sensitive token
# ------------------------------------------------------------------ #
import random

def generate_reset_token():
    # random is NOT cryptographically secure
    return str(random.randint(100000, 999999))


# ------------------------------------------------------------------ #
# Main demo
# ------------------------------------------------------------------ #
if __name__ == "__main__":
    register_user("alice", "password123")
    user = login("alice", "password123")
    print("Logged in:", user)
    token = generate_reset_token()
    print("Reset token:", token)
