from passlib.context import CryptContext
from jose import jwt
import os

pwd_context = CryptContext(
    schemes=["argon2"],
    deprecated="auto"
)

SECRET_KEY = os.getenv("JWT_SECRET", "supersecretkey")
ALGORITHM = "HS256"

def hash_password(password: str) -> str:
    return pwd_context.hash(password)

def verify_password(input_password: str, stored_password: str) -> bool:
    return pwd_context.verify(input_password, stored_password)

def create_token(email: str) -> str:
    data = {"email": email}
    return jwt.encode(data, SECRET_KEY, algorithm=ALGORITHM)