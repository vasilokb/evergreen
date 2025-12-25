from fastapi import FastAPI

from app.client.router import router as client_router

app = FastAPI(docs_url="/swagger-ui/index.html")


@app.get("/")
def home_page():
    return {"message": "Добро пожаловать!"}


app.include_router(client_router)
