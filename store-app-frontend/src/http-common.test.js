import http from "./http-common";

describe("http-common", () => {
  test("uses HTTPS baseURL and keeps default headers", () => {
    expect(http.defaults.baseURL).toBe("https://localhost:8080");
    expect(http.defaults.headers["Content-type"]).toBe("application/json");
    expect(http.defaults.headers["Access-Control-Allow-Origin"]).toBe("*");
  });
});
