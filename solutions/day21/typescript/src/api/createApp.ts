import express, { type Request, type Response } from "express";
import type { DistributeWater } from "../application/ports/distributeWater";
import type { DistributionRequest } from "../application/distributionRequest";

export function createApp(useCase: DistributeWater) {
  const app = express();
  app.use(express.json());

  app.post("/distribution", (request: Request, response: Response) => {
    const body: unknown = request.body;
    if (!isDistributionRequest(body)) {
      response.status(400).json({ error: "availableLitres must be a non-negative integer." });
      return;
    }

    response.json(useCase.execute(body));
  });

  return app;
}

function isDistributionRequest(body: unknown): body is DistributionRequest {
  if (typeof body !== "object" || body === null || !("availableLitres" in body)) {
    return false;
  }
  return typeof body.availableLitres === "number"
    && Number.isInteger(body.availableLitres)
    && body.availableLitres >= 0;
}
