from http.cookies import SimpleCookie
from pathlib import Path
from urllib.parse import urlsplit


def zap_pre_shutdown(zap):
    target = "http://app:8080/login"
    for message in zap.core.messages(baseurl=target):
        request = message["requestHeader"].splitlines()[0].split()
        response = message["responseHeader"].splitlines()

        if len(request) < 2 or request[0] != "GET":
            continue
        if urlsplit(request[1]).path != "/login":
            continue
        if not response or response[0].split()[1:2] != ["200"]:
            continue

        for header in response[1:]:
            name, _, value = header.partition(":")
            if name.lower() != "set-cookie":
                continue
            cookies = SimpleCookie()
            cookies.load(value.strip())
            session = cookies.get("JSESSIONID")
            if session and session["httponly"]:
                Path("/zap/wrk/login-ok.txt").write_text(
                    "GET /login : HTTP 200, JSESSIONID avec HttpOnly\n"
                )
                return