import { describe, expect, it } from "bun:test";
import { ApiClientError, apiRequest } from "./client";

describe("apiRequest client wrapper", () => {
  it("attaches Bearer token and parses JSON body on success", async () => {
    let capturedHeaders = null;
    const mockFetch = async (_url, options) => {
      capturedHeaders = options.headers;
      return new Response(JSON.stringify([{ id: 1, name: "Vertex Analytics" }]), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      });
    };

    const result = await apiRequest("/organisations", {
      token: "jwt-token-123",
      fetchImpl: mockFetch,
    });

    expect(capturedHeaders.Authorization).toBe("Bearer jwt-token-123");
    expect(result).toHaveLength(1);
    expect(result[0].name).toBe("Vertex Analytics");
  });

  it("handles 204 No Content responses cleanly", async () => {
    const mockFetch = async () => new Response(null, { status: 204 });
    const result = await apiRequest("/organisations/1", {
      method: "DELETE",
      token: "jwt-token-123",
      fetchImpl: mockFetch,
    });
    expect(result).toBeNull();
  });

  it("maps structured backend ApiError JSON into ApiClientError", async () => {
    const mockFetch = async () =>
      new Response(
        JSON.stringify({
          status: 400,
          message: "Validation failed",
          fieldErrors: { name: "Organisation name is required" },
        }),
        { status: 400, headers: { "Content-Type": "application/json" } }
      );

    let caught = null;
    try {
      await apiRequest("/organisations", {
        method: "POST",
        body: { name: "" },
        fetchImpl: mockFetch,
      });
    } catch (err) {
      caught = err;
    }

    expect(caught).toBeInstanceOf(ApiClientError);
    expect(caught.status).toBe(400);
    expect(caught.fieldErrors.name).toBe("Organisation name is required");
  });
});
