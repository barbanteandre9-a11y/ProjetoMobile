import os
from datetime import timedelta

BASE_DIR = os.path.abspath(os.path.dirname(__file__))


class Config:
    DATABASE = os.path.join(BASE_DIR, "psiconnect.db")

    JWT_SECRET_KEY = "psiconnect-chave-secreta"
    JWT_ACCESS_TOKEN_EXPIRES = timedelta(hours=2)