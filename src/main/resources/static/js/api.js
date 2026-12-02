/**
 * Thin fetch wrapper around the Payment Transfer REST API.
 *
 * The whole app (UI + API) is served from the same origin behind the
 * `server.servlet.context-path: /api` prefix, so all endpoints are reached at
 * `/api/...`. No CORS configuration is needed.
 */
(function (global) {
    "use strict";

    var API_BASE = "/api";

    /** Error raised for non-2xx responses, carrying the parsed error body. */
    function ApiError(status, body) {
        var message = body && body.description ? body.description : "Request failed (" + status + ")";
        this.name = "ApiError";
        this.message = message;
        this.status = status;
        this.code = body && body.code;
        this.description = body && body.description;
        this.fields = body && body.fields ? body.fields : [];
    }
    ApiError.prototype = Object.create(Error.prototype);
    ApiError.prototype.constructor = ApiError;

    function buildUrl(path, params) {
        var url = API_BASE + path;
        if (params) {
            var qs = Object.keys(params)
                .map(function (key) {
                    return encodeURIComponent(key) + "=" + encodeURIComponent(params[key]);
                })
                .join("&");
            if (qs) {
                url += "?" + qs;
            }
        }
        return url;
    }

    function request(method, path, params, body) {
        var options = {
            method: method,
            headers: {
                Accept: "application/json"
            }
        };

        if (body !== undefined && body !== null) {
            options.headers["Content-Type"] = "application/json";
            options.body = JSON.stringify(body);
        }

        return fetch(buildUrl(path, params), options).then(function (response) {
            var contentType = response.headers.get("content-type") || "";
            var payload = response.status === 204
                ? null
                : contentType.indexOf("application/json") !== -1
                    ? response.json()
                    : response.text();

            return Promise.resolve(payload).then(function (data) {
                if (!response.ok) {
                    var normalized = data;
                    if (typeof data === "string") {
                        normalized = { description: data };
                    }
                    throw new ApiError(response.status, normalized);
                }
                return data;
            });
        });
    }

    global.api = {
        API_BASE: API_BASE,
        ApiError: ApiError,
        get: function (path, params) {
            return request("GET", path, params);
        },
        post: function (path, body) {
            return request("POST", path, null, body);
        }
    };
})(window);
