"""Порт MainFailureContractTest: українські повідомлення помилок запуску й код завершення."""
from __future__ import annotations

import errno
import os
import socket
import sqlite3
import subprocess
import sys
from pathlib import Path

import pytest

from eventrental import main

ROOT = Path(__file__).resolve().parent.parent


def test_report_failure_prints_once_with_code_1(capsys):
    assert main.report_failure("Порт 8080 зайнятий.") == 1
    assert capsys.readouterr().out == "ВІДМОВА: Порт 8080 зайнятий.\n"


def test_failure_message_by_exception_type():
    bind = OSError(errno.EADDRINUSE, "Address already in use")
    try:
        try:
            raise bind
        except OSError as cause:
            raise RuntimeError("generic bind error") from cause
    except RuntimeError as wrapped:
        assert main.failure_message(wrapped) == "Порт 8080 зайнятий."
    db = RuntimeError("db")
    db.__cause__ = sqlite3.OperationalError("database unavailable")
    assert main.failure_message(db) == "Не вдалося відкрити або підготувати базу даних SQLite."
    assert main.failure_message(RuntimeError("some unexpected problem")) == "Не вдалося запустити вебсервер."


@pytest.mark.skipif(os.environ.get("EVENTRENTAL_SKIP_PORT_TEST") == "1", reason="порт 8080 недоступний")
def test_busy_port_8080_prints_message_and_exits_1(tmp_path):
    with socket.socket() as blocker:
        try:
            blocker.bind(("0.0.0.0", 8080))
        except OSError:
            pytest.skip("порт 8080 уже зайнятий іншою програмою")
        blocker.listen(1)
        env = dict(os.environ, PYTHONPATH=str(ROOT / "src"), PYTHONUTF8="1", PYTHONIOENCODING="utf-8")
        completed = subprocess.run([sys.executable, "-m", "eventrental"], cwd=tmp_path, env=env,
                                   capture_output=True, text=True, encoding="utf-8", timeout=60)
    assert completed.returncode == 1
    assert completed.stdout == "ВІДМОВА: Порт 8080 зайнятий.\n"
