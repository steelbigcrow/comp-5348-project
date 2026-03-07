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
    expect(http.defaults.withCredentials).toBe(true);
  });

  test("uses REACT_APP_API_BASE_URL when provided", () => {
    process.env.REACT_APP_API_BASE_URL = "https://api.example.test:9000";
    jest.resetModules();
    const http = require("./http-common").default;

    expect(http.defaults.baseURL).toBe("https://api.example.test:9000");
  });

  test("adds Authorization header from the stored auth session", async () => {
    delete process.env.REACT_APP_API_BASE_URL;
    jest.resetModules();
    sessionStorage.setItem(
      "authSession",
      JSON.stringify({
        userId: 3,
        accessToken: "stored-token",
        user: { id: 3 },
      }),
    );
    sessionStorage.setItem("userId", "3");

    const http = require("./http-common").default;
    const requestInterceptor = http.interceptors.request.handlers[0].fulfilled;

    const config = await requestInterceptor({ headers: {} });

    expect(config.headers.Authorization).toBe("Bearer stored-token");
  });

  test("refreshes the access token and retries the original request after 401", async () => {
    delete process.env.REACT_APP_API_BASE_URL;
    jest.resetModules();

    const http = require("./http-common").default;
    const axios = require("axios").default;
    const httpInstance = axios.create.mock.results[0].value;
    const refreshInstance = axios.create.mock.results[1].value;

    sessionStorage.setItem(
      "authSession",
      JSON.stringify({
        userId: 11,
        accessToken: "expired-token",
        user: { id: 11 },
      }),
    );
    sessionStorage.setItem("userId", "11");

    refreshInstance.post.mockResolvedValueOnce({
      data: {
        accessToken: "refreshed-token",
        user: { id: 11 },
      },
    });
    httpInstance.request.mockResolvedValueOnce({ status: 200, data: { ok: true } });

    const responseInterceptor = http.interceptors.response.handlers[0].rejected;
    const result = await responseInterceptor({
      response: { status: 401 },
      config: {
        url: "/store/me/info",
        headers: {},
      },
    });

    expect(refreshInstance.post).toHaveBeenCalledWith("/store/auth/refresh", {});
    expect(httpInstance.request).toHaveBeenCalledWith(
      expect.objectContaining({
        _retry: true,
        headers: expect.objectContaining({
          Authorization: "Bearer refreshed-token",
        }),
      }),
    );
    expect(result).toEqual({ status: 200, data: { ok: true } });
    expect(JSON.parse(sessionStorage.getItem("authSession"))).toEqual({
      userId: 11,
      accessToken: "refreshed-token",
      user: { id: 11 },
    });
  });
});
