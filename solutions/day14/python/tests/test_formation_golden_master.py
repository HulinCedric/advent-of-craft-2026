from pathlib import Path

from reindeer_scheduling.__main__ import main

APPROVED = Path(__file__).parent / "formation.approved.txt"
RECEIVED = Path(__file__).parent / "formation.received.txt"


def test_main_prints_the_approved_formation(capsys):
    main()
    received = capsys.readouterr().out.replace("\r\n", "\n")
    approved = APPROVED.read_text(encoding="utf-8").replace("\r\n", "\n")
    if approved != received:
        RECEIVED.write_text(received, encoding="utf-8")
    else:
        RECEIVED.unlink(missing_ok=True)
    assert received == approved
