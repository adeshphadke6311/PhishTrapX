from fastapi import APIRouter, HTTPException
from models.user_model import UserRegister, UserLogin
from database.connection import users_collection
from utils.security import hash_password, verify_password, create_token

auth_router = APIRouter()

@auth_router.post("/register")
def register(user: UserRegister):
    existing = users_collection.find_one({"email": user.email})
    if existing:
        raise HTTPException(status_code=400, detail="User already exists")

    if len(user.password.encode("utf-8")) > 72:
        raise HTTPException(status_code=400, detail="Password too long (max 72 chars)")

    hashed = hash_password(user.password)
    users_collection.insert_one({
        "name": user.name,
        "email": user.email,
        "password": hashed
    })

    return {"status": "success", "message": "User registered successfully"}

@auth_router.post("/login")
def login(user: UserLogin):
    existing = users_collection.find_one({"email": user.email})
    if not existing:
        raise HTTPException(status_code=401, detail="User not found")

    if not verify_password(user.password, existing["password"]):
        raise HTTPException(status_code=401, detail="Wrong password")

    token = create_token(user.email)
    return {"status": "success", "token": token, "email": user.email, "name": existing["name"]}