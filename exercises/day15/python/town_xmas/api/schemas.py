from pydantic import BaseModel, ConfigDict, Field


class DistributionPayload(BaseModel):
    available_litres: int = Field(alias="availableLitres")

    model_config = ConfigDict(populate_by_name=True)


class AllocationResponse(BaseModel):
    zone_id: str = Field(alias="zoneId")
    zone_name: str = Field(alias="zoneName")
    litres: int
    priority: int

    model_config = ConfigDict(populate_by_name=True)
