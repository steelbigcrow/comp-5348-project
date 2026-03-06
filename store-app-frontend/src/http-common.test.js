describe("http-common", () => {
  const originalEnvBaseUrl = process.env.REACT_APP_API_BASE_URL;

  afterEach(() => {
    if (originalEnvBaseUrl === undefined) {
      delete process.env.REACT_APP_API_BASE_URL;
    } else {
      process.env.REACT_APP_API_BASE_URL = originalEnvBaseUrl;
    }
    jest.resetModules();
  });

  test("uses default HTTPS baseURL and keeps default headers", () => {
    delete process.env.REACT_APP_API_BASE_URL;
    jest.resetModules();
    const http = require("./http-common").default;

    expect(http.defaults.baseURL).toBe("https://localhost:8080");
    expect(http.defaults.headers["Content-type"]).toBe("application/json");
    expect(http.defaults.headers["Access-Control-Allow-Origin"]).toBe("*");
  });

  test("uses REACT_APP_API_BASE_URL when provided", () => {
    process.env.REACT_APP_API_BASE_URL = "https://api.example.test:9000";
    jest.resetModules();
    const http = require("./http-common").default;

    expect(http.defaults.baseURL).toBe("https://api.example.test:9000");
  });
});
