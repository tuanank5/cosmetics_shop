"""Reuse the archived parser, keeping this run's artifact directory and identities."""
from pathlib import Path
source=Path(__file__).resolve().parent.parent/'BEAUTYSHOP-FINAL-ACCEPTANCE-01/results.py'
exec(compile(source.read_text(encoding='utf-8'),str(source),'exec'),{'__file__':__file__,'__name__':'__main__'})
