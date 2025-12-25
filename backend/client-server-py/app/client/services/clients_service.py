from uuid import UUID

from fastapi import HTTPException, status
from loguru import logger
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.orm import joinedload, selectinload

from app.client.dao import ClientDAO, TelNumberDAO
from app.client.models import Client
from app.client.schemas import (
    ClientActivationResponse,
    ClientActiveFilter,
    ClientBase,
    ClientDetailedResponse,
    ClientInfo,
    ClientIsActive,
    ClientListResponse,
    ClientPhone,
    ClientPhoneID,
    ClientSearchInfo,
    ClientSearchQuery,
    ClientSearchResponse,
    ClientUpdateResult,
    ClientUUID,
    MetaResponse,
    SortOrder,
)


class ClientService:
    @staticmethod
    async def create(session: AsyncSession, client_data: ClientInfo):
        logger.info("Создание нового клиента")
        try:
            client = await ClientDAO.add(
                session=session,
                values=ClientBase(**client_data.model_dump(exclude={"phones"}))
            )
            if not client:
                logger.warning("Не удалось создать клиента в базе данных")
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="Не удалось создать клиента"
                )

            phones = [ClientPhone(telNumber=phone, client_id=client.id) for phone in client_data.phones]
            await TelNumberDAO.add_many(session=session, values=phones)
            await session.commit()

            logger.success(f"Клиент успешно создан: ID={client.id}, телефонов: {len(phones)}")
            return client

        except Exception as e:
            logger.error(f"Ошибка при создании клиента: {e}")
            await session.rollback()
            raise

    @staticmethod
    async def update(session: AsyncSession, client_id: UUID, client_data: ClientInfo):
        logger.info(f"Обновление клиента: ID={client_id}")
        try:
            updated = await ClientDAO.update(
                session=session,
                filters=ClientUUID(clientId=client_id),
                values=ClientBase(**client_data.model_dump(exclude={"phones"}))
            )
            if not updated:
                logger.warning(f"Клиент не найден для обновления: ID={client_id}")
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="Не удалось обновить клиента"
                )

            await TelNumberDAO.delete_many(session=session, filters=ClientPhoneID(client_id=client_id))
            phones = [ClientPhone(telNumber=phone, client_id=client_id) for phone in client_data.phones]
            await TelNumberDAO.add_many(session=session, values=phones)
            await session.commit()

            logger.success(f"Клиент успешно обновлен: ID={client_id}, телефонов: {len(phones)}")
            return {"message": "Клиент успешно изменен"}

        except Exception as e:
            logger.error(f"Ошибка при обновлении клиента {client_id}: {e}")
            await session.rollback()
            raise

    @staticmethod
    async def get_clients_list(
            session: AsyncSession,
            page: int,
            limit: int,
            is_active: bool | None,
            sort_client_name: SortOrder | None
    ) -> ClientListResponse:

        logger.info(
            f"Получение списка клиентов: page={page}, limit={limit}, is_active={is_active}, sort={sort_client_name}")

        try:
            filters = ClientIsActive(is_active=is_active) if is_active is not None else None

            order_by = None
            if sort_client_name:
                if sort_client_name == SortOrder.ASC:
                    order_by = Client.name_client.asc()
                elif sort_client_name == SortOrder.DESC:
                    order_by = Client.name_client.desc()

            offset = (page - 1) * limit

            clients = await ClientDAO.find_all(
                session=session,
                filters=filters,
                order_by=order_by,
                limit=limit,
                offset=offset
            )

            total_count = await ClientDAO.count(session=session, filters=filters)
            total_pages = (total_count + limit - 1) // limit

            client_items = [
                ClientSearchInfo(
                    name_client=client.name_client,
                    inn=client.inn,
                    ogrn=client.ogrn,
                    isActive=client.is_active,
                )
                for client in clients
            ]

            logger.info(f"Найдено клиентов: {len(client_items)}, всего: {total_count}, страниц: {total_pages}")

            return ClientListResponse(
                totalItems=client_items,
                meta=MetaResponse(
                    page=page,
                    totalPages=total_pages,
                    sortClientName=sort_client_name
                )
            )

        except Exception as e:
            logger.error(f"Ошибка при получении списка клиентов: {e}")
            raise

    @staticmethod
    async def get_client_detailed_info(session: AsyncSession, client_id: UUID) -> ClientDetailedResponse:
        try:
            logger.info(f"Запрос детальной информации о клиенте {client_id}")
            query = (
                select(Client)
                .options(
                    joinedload(Client.form_ownership),
                    joinedload(Client.okved),
                    joinedload(Client.business_volume),
                    joinedload(Client.representative),
                    selectinload(Client.phones)
                )
                .where(Client.id == client_id)
            )

            result = await session.execute(query)
            logger.debug(f"SQLAlchemy запрос: {query}")

            client = result.unique().scalar_one_or_none()
            if client is None:
                raise HTTPException(status_code=404, detail=f"Клиент с id: {client_id} не найден!")
            logger.info(f"Клиент {client_id} найден: {client.full_name_client}")
            data_dict = {
                "inn": client.inn,
                "ogrn": client.ogrn,
                "full_name_client": client.full_name_client,
                "name_client": client.name_client,
                "form_ownership": client.form_ownership.full_name if client.form_ownership else None,
                "form_ownership_abb": client.form_ownership.name if client.form_ownership else None,
                "okved": client.okved.code if client.okved else None,
                "business_vol": client.business_volume.category if client.business_volume else None,
                "address_legal": client.address_legal,
                "client_representative": client.representative.full_name if client.representative else None,
                "job": client.representative.job_title if client.representative else None,
                "email": client.representative.email if client.representative else None,
                "revenue": client.revenue,
                "manager_id": client.manager_id,
                "cur_acc_id": client.cur_acc_id,
                "is_active": client.is_active,
                "tel_number": [phone.number for phone in client.phones] if client.phones else []

            }
            logger.debug(f"Собранные данные клиента {client_id}: {data_dict}")
            return ClientDetailedResponse(**data_dict)
        except HTTPException as e:
            raise HTTPException(status_code=404, detail=f"Клиент с id: {client_id} не найден!") from e
        except Exception as e:
            logger.error(f"Ошибка при получении детальной информации о клиенте {client_id}: {e}")
            raise

    @staticmethod
    async def get_search_client(query_params: ClientSearchQuery, session: AsyncSession):
        logger.info(f"Поиск клиентов по параметрам: {query_params.model_dump()}")

        try:
            clients = await ClientDAO.find_all(
                session=session,
                filters=query_params,
            )

            clients_response = []
            for client in clients:
                clients_response.append(
                    ClientSearchInfo(
                        name_client=client.name_client,
                        inn=client.inn,
                        ogrn=client.ogrn,
                        isActive=client.is_active,
                    )
                )

            logger.info(f"Найдено клиентов по поиску: {len(clients_response)}")
            return ClientSearchResponse(clients=clients_response)

        except Exception as e:
            logger.error(f"Ошибка при поиске клиентов: {e}")
            raise

    @staticmethod
    async def update_active_status(
            data: ClientActiveFilter,
            session: AsyncSession
    ):
        logger.info(f"Обновление статуса активности для {len(data.uuid_clients)} клиентов: is_active={data.is_active}")

        try:
            update_records = []
            for uuid_client in data.uuid_clients:
                update_records.append(
                    ClientUpdateResult(
                        id=uuid_client,
                        is_active=data.is_active
                    )
                )

            result = await ClientDAO.bulk_update(session, update_records)

            updated_clients = []
            for uuid_client in data.uuid_clients:
                updated_clients.append(
                    ClientUpdateResult(
                        id=uuid_client,
                        is_active=data.is_active
                    )
                )

            await session.commit()

            logger.success(f"Статус активности обновлен для {len(updated_clients)} клиентов")
            return ClientActivationResponse(updatedClients=updated_clients)

        except Exception as e:
            logger.error(f"Ошибка при обновлении статуса активности: {e}")
            await session.rollback()
            raise
