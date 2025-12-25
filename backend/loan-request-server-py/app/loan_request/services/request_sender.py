import asyncio
import re
import aiohttp
from aiohttp.web_response import Response
from aiohttp import ClientSession, ClientTimeout

from loguru import logger
from typing import Dict, List

from app.loan_request.exceptions import UrlException, MethodException


class RequestSender:
    def __init__(self, *requests: Dict[str, str | dict], aiohttp_session: ClientSession | None = None):
        self.available_methods = {'GET', 'POST', 'PUT', 'PATCH', 'DELETE'}
        self._validate(requests)
        self.__requests = requests
        self._aiohttp_session = aiohttp_session

        self._job_list = []
        self._responses = []

        self.must_close_session = False

    def _fill_jobs_list(self, jobs: tuple | list) -> None:
        for req in jobs:
            self._job_list.append(self._fetch(req))

    async def __aenter__(self):
        if self._aiohttp_session is None:
            self._aiohttp_session = ClientSession(timeout=ClientTimeout(total=1.5))
            self.must_close_session = True

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        if self.must_close_session:
            await self._aiohttp_session.close()
            self._aiohttp_session = None
            self.must_close_session = False

    async def get_response_or_none(self) -> List[Response]:
        await self.send_request()
        return self._responses

    @property
    def requests(self):
        return self.__requests

    @requests.setter
    def requests(self, urls: list):
        self.__requests = tuple(urls)

    def _validate(self, requests: tuple) -> None:
        for req in requests:
            url = req.get('url', None)
            if not re.match(r'^https://\w+\.\w{2,3}', url):
                raise UrlException(f'Invalid url: {url}')
            if url is None:
                raise UrlException("Missing url")
            if req.get("method").upper() not in self.available_methods:
                raise MethodException(f"method with url [{req.get("url")}] is not available,"
                                      " must be in ['GET', 'POST', 'PUT', 'PATCH', 'DELETE']")

    async def _fetch(self, req: dict):
        async with getattr(self._aiohttp_session, req.get("method").lower())(
                req.get("url"),
                data=req.get("payload"),
                headers=req.get("headers"),
                cookies=req.get("cookies"),
                params=req.get("params"),
        ) as resp:
            return resp

    def __add__(self, other: dict):
        self._validate((other,))
        self.__requests += (other,)

    async def send_request(self) -> None:
        self._fill_jobs_list(self.__requests)

        try:
            self._responses = await asyncio.gather(*self._job_list)

        except asyncio.TimeoutError:
            logger.info("Sender's Timeout", exc_info=True)
            self._responses = None

        except aiohttp.ClientConnectorError:
            logger.error("Sender's ClientConnectorError", exc_info=True)
            self._responses = None

    def __repr__(self):
        return f"Requests : {[i for i in self.requests]}"