/**
 * Payment Transfer web UI.
 *
 * Wires the static page to the existing REST endpoints (all under `/api`):
 *   - POST /transfer                     -> submit a transfer
 *   - POST /transfers/{id}/refund        -> refund a transaction
 *   - GET  /accounts (paged)             -> account list
 *   - GET  /accounts/{id}                -> account details
 *   - GET  /accounts/{id}/transactions   -> transaction history
 *   - GET  /fees/estimate?amount=        -> live fee estimate
 *   - GET  /limits                       -> min/max transfer amounts
 *   - GET  /faq, /working-hours, /version
 *   - GET  /cities, /countries, /banks, /currencies
 */
(function () {
    "use strict";

    var state = {
        accountsPage: 0,
        accountsPageSize: 20,
        accountsTotalPages: 0,
        historyPage: 0,
        historyPageSize: 20,
        selectedAccountId: null
    };

    function $(selector) {
        return document.querySelector(selector);
    }

    function escapeHtml(value) {
        return String(value === null || value === undefined ? "" : value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function formatAmount(value) {
        var number = Number(value);
        if (Number.isNaN(number)) {
            return String(value);
        }
        return number.toLocaleString(undefined, {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    function formatDateTime(value) {
        if (!value) {
            return "";
        }
        var date = new Date(value);
        if (Number.isNaN(date.getTime())) {
            return String(value);
        }
        return date.toLocaleString();
    }

    function setBusy(button, busy) {
        if (!button) {
            return;
        }
        button.disabled = busy;
        if (busy) {
            button.dataset.label = button.textContent;
            button.textContent = "Working…";
        } else if (button.dataset.label) {
            button.textContent = button.dataset.label;
        }
    }

    function showResult(element, type, message, fields) {
        element.className = "result visible " + type;
        var html = '<p>' + escapeHtml(message) + "</p>";
        if (fields && fields.length) {
            html += '<ul class="error-fields">';
            fields.forEach(function (field) {
                var label = field.fieldName ? field.fieldName + ": " : "";
                html += "<li>" + escapeHtml(label + field.message) + "</li>";
            });
            html += "</ul>";
        }
        element.innerHTML = html;
    }

    function clearResult(element) {
        element.className = "result";
        element.innerHTML = "";
    }

    function handleApiError(element, error) {
        if (error && error.name === "ApiError") {
            showResult(element, "error", error.description || error.message, error.fields);
        } else {
            showResult(element, "error", "Unexpected error: " + (error && error.message ? error.message : error));
        }
    }

    /* ------------------------------------------------------------------ *
     * Transfer form
     * ------------------------------------------------------------------ */

    function loadLimits() {
        api.get("/limits")
            .then(function (limits) {
                $("#limits-hint").textContent =
                    "Allowed amount: between " +
                    formatAmount(limits.minAmount) +
                    " and " +
                    formatAmount(limits.maxAmount) +
                    ".";
            })
            .catch(function () {
                $("#limits-hint").textContent = "";
            });
    }

    function loadFeeEstimate() {
        var amount = $("#amount").value;
        var hint = $("#fee-estimate");
        var parsed = Number(amount);
        if (amount === "" || Number.isNaN(parsed) || parsed <= 0) {
            hint.textContent = "Fee estimate appears here.";
            return;
        }
        api.get("/fees/estimate", { amount: amount })
            .then(function (estimate) {
                hint.textContent =
                    "Estimated fee: " + formatAmount(estimate.fee) + " on " + formatAmount(estimate.amount) + ".";
            })
            .catch(function () {
                hint.textContent = "Fee estimate unavailable.";
            });
    }

    function populateAccountSelects(accounts) {
        var sender = $("#sender");
        var recipient = $("#recipient");
        var previousSender = sender.value;
        var previousRecipient = recipient.value;

        var options = accounts
            .map(function (account) {
                return (
                    '<option value="' +
                    escapeHtml(account.id) +
                    '">' +
                    escapeHtml(account.id + " — " + account.holderName + " (" + formatAmount(account.balance) + ")") +
                    "</option>"
                );
            })
            .join("");

        sender.innerHTML = options;
        recipient.innerHTML = options;

        if (previousSender) {
            sender.value = previousSender;
        }
        if (previousRecipient) {
            recipient.value = previousRecipient;
        }
    }

    function onTransferSubmit(event) {
        event.preventDefault();
        var result = $("#transfer-result");
        clearResult(result);

        var payload = {
            senderAccountId: $("#sender").value,
            recipientAccountId: $("#recipient").value,
            amount: Number($("#amount").value),
            description: $("#description").value
        };

        var submit = $("#transfer-submit");
        setBusy(submit, true);
        api.post("/transfer", payload)
            .then(function (transaction) {
                showResult(
                    result,
                    "success",
                    "Transfer complete. Transaction #" + transaction.id + " (" + formatAmount(transaction.amount) + ")."
                );
                $("#description").value = "";
                loadFeeEstimate();
                loadAccounts();
                if (state.selectedAccountId) {
                    loadAccountDetails(state.selectedAccountId);
                    state.historyPage = 0;
                    loadAccountHistory(state.selectedAccountId);
                }
            })
            .catch(function (error) {
                handleApiError(result, error);
            })
            .then(function () {
                setBusy(submit, false);
            });
    }

    /* ------------------------------------------------------------------ *
     * Accounts
     * ------------------------------------------------------------------ */

    function loadAccounts() {
        api.get("/accounts", { page: state.accountsPage, size: state.accountsPageSize })
            .then(function (page) {
                state.accountsTotalPages = page.totalPages || 0;
                renderAccounts(page.content || []);
                renderPagination(page);
            })
            .catch(function (error) {
                $("#account-list").innerHTML =
                    '<li class="muted">Could not load accounts: ' + escapeHtml(error.message) + "</li>";
                $("#account-pagination").innerHTML = "";
            });
    }

    function renderAccounts(accounts) {
        var list = $("#account-list");
        list.innerHTML = "";

        if (!accounts.length) {
            list.innerHTML = '<li class="muted">No accounts found.</li>';
            return;
        }

        accounts.forEach(function (account) {
            var item = document.createElement("li");
            item.dataset.accountId = account.id;
            if (account.id === state.selectedAccountId) {
                item.classList.add("selected");
            }

            var id = document.createElement("span");
            id.className = "account-id";
            id.textContent = account.id;

            var holder = document.createElement("span");
            holder.className = "account-holder";
            holder.textContent = account.holderName;

            var balance = document.createElement("span");
            balance.className = "account-balance";
            balance.textContent = formatAmount(account.balance);

            item.appendChild(id);
            item.appendChild(holder);
            item.appendChild(balance);
            item.addEventListener("click", function () {
                selectAccount(account.id);
            });

            list.appendChild(item);
        });

        // Refresh the account dropdowns whenever the account list changes.
        populateAccountSelects(accounts);
    }

    function renderPagination(page) {
        var container = $("#account-pagination");
        container.innerHTML = "";

        var prev = document.createElement("button");
        prev.className = "btn btn-ghost";
        prev.textContent = "Previous";
        prev.disabled = page.number <= 0;
        prev.addEventListener("click", function () {
            state.accountsPage = page.number - 1;
            loadAccounts();
        });

        var next = document.createElement("button");
        next.className = "btn btn-ghost";
        next.textContent = "Next";
        next.disabled = page.number + 1 >= page.totalPages;
        next.addEventListener("click", function () {
            state.accountsPage = page.number + 1;
            loadAccounts();
        });

        var label = document.createElement("span");
        label.textContent = "Page " + (page.number + 1) + " of " + (page.totalPages || 1);

        container.appendChild(prev);
        container.appendChild(label);
        container.appendChild(next);
    }

    function selectAccount(accountId) {
        state.selectedAccountId = accountId;
        state.historyPage = 0;
        Array.prototype.forEach.call(document.querySelectorAll("#account-list li"), function (item) {
            item.classList.toggle("selected", item.dataset.accountId === accountId);
        });
        loadAccountDetails(accountId);
        loadAccountHistory(accountId);
    }

    function loadAccountDetails(accountId) {
        api.get("/accounts/" + encodeURIComponent(accountId))
            .then(function (account) {
                $("#account-details").innerHTML =
                    '<div class="key-value">' +
                    '<div class="row"><span class="key">Account ID</span><span>' + escapeHtml(account.id) + "</span></div>" +
                    '<div class="row"><span class="key">Holder</span><span>' + escapeHtml(account.holderName) + "</span></div>" +
                    '<div class="row"><span class="key">Balance</span><span>' + formatAmount(account.balance) + "</span></div>" +
                    "</div>";
            })
            .catch(function (error) {
                $("#account-details").innerHTML =
                    '<p class="muted">Could not load account details: ' + escapeHtml(error.message) + "</p>";
            });
    }

    function loadAccountHistory(accountId) {
        api.get("/accounts/" + encodeURIComponent(accountId) + "/transactions", {
            page: state.historyPage,
            size: state.historyPageSize
        })
            .then(function (page) {
                renderHistory(accountId, page);
            })
            .catch(function (error) {
                $("#account-history").innerHTML =
                    '<p class="muted">Could not load history: ' + escapeHtml(error.message) + "</p>";
            });
    }

    function renderHistory(accountId, page) {
        var transactions = (page && page.content) || [];
        var container = $("#account-history");
        container.innerHTML = "";

        if (!transactions.length) {
            container.innerHTML = '<p class="muted">No transactions for this account.</p>';
            return;
        }

        var table = document.createElement("table");
        var thead = document.createElement("thead");
        thead.innerHTML =
            "<tr><th>ID</th><th>Type</th><th>Counterparty</th><th>Amount</th><th>Description</th><th>Date</th><th></th></tr>";
        table.appendChild(thead);

        var tbody = document.createElement("tbody");
        transactions.forEach(function (transaction) {
            var tr = document.createElement("tr");
            var isReversal = !!transaction.reversalOfTransactionId;
            var outgoing = transaction.type
                ? transaction.type === "OUTGOING"
                : transaction.senderAccountId === accountId;
            var counterpart = outgoing ? transaction.recipientAccountId : transaction.senderAccountId;
            var signedAmount = outgoing ? -Number(transaction.amount) : Number(transaction.amount);

            var typeCell = document.createElement("td");
            if (isReversal) {
                typeCell.innerHTML =
                    '<span class="tag refund">Refund</span> (of #' + escapeHtml(transaction.reversalOfTransactionId) + ")";
            } else {
                typeCell.innerHTML =
                    '<span class="tag ' + (outgoing ? "outgoing" : "incoming") + '">' +
                    (outgoing ? "Outgoing" : "Incoming") +
                    "</span>";
            }

            tr.innerHTML =
                "<td class='num'>" + escapeHtml(transaction.id) + "</td>" +
                "<td></td>" +
                "<td>" + escapeHtml(counterpart) + "</td>" +
                "<td class='num'>" + (signedAmount >= 0 ? "+" : "") + formatAmount(signedAmount) + "</td>" +
                "<td>" + escapeHtml(transaction.description) + "</td>" +
                "<td>" + escapeHtml(formatDateTime(transaction.createdOn)) + "</td>" +
                "<td></td>";

            tr.children[1].appendChild(typeCell);

            var actionCell = tr.children[6];
            if (!isReversal) {
                var refundButton = document.createElement("button");
                refundButton.className = "btn btn-ghost";
                refundButton.textContent = "Refund";
                refundButton.addEventListener("click", function () {
                    refundTransaction(transaction.id, refundButton, accountId);
                });
                actionCell.appendChild(refundButton);
            }

            tbody.appendChild(tr);
        });

        table.appendChild(tbody);
        container.appendChild(table);

        renderHistoryPagination(page);
    }

    function renderHistoryPagination(page) {
        if (!page) {
            return;
        }
        var container = $("#account-history");
        var nav = document.createElement("div");
        nav.className = "pagination";

        var prev = document.createElement("button");
        prev.className = "btn btn-ghost";
        prev.textContent = "Previous";
        prev.disabled = page.number <= 0;
        prev.addEventListener("click", function () {
            state.historyPage = page.number - 1;
            loadAccountHistory(state.selectedAccountId);
        });

        var next = document.createElement("button");
        next.className = "btn btn-ghost";
        next.textContent = "Next";
        next.disabled = page.number + 1 >= page.totalPages;
        next.addEventListener("click", function () {
            state.historyPage = page.number + 1;
            loadAccountHistory(state.selectedAccountId);
        });

        var label = document.createElement("span");
        label.textContent = "Page " + (page.number + 1) + " of " + (page.totalPages || 1);

        nav.appendChild(prev);
        nav.appendChild(label);
        nav.appendChild(next);
        container.appendChild(nav);
    }

    function refundTransaction(transactionId, button, accountId) {
        setBusy(button, true);
        api.post("/transfers/" + transactionId + "/refund")
            .then(function () {
                loadAccounts();
                loadAccountDetails(accountId);
                state.historyPage = 0;
                loadAccountHistory(accountId);
            })
            .catch(function (error) {
                var result = $("#transfer-result");
                if (error && error.name === "ApiError") {
                    showResult(result, "error", error.description || error.message, error.fields);
                } else {
                    showResult(result, "error", "Refund failed: " + (error && error.message ? error.message : error));
                }
                setBusy(button, false);
            });
    }

    /* ------------------------------------------------------------------ *
     * Informational panels
     * ------------------------------------------------------------------ */

    function loadVersion() {
        api.get("/version")
            .then(function (version) {
                $("#version-badge").textContent = "version " + version.version;
            })
            .catch(function () {
                $("#version-badge").textContent = "version unavailable";
            });
    }

    function loadFaq() {
        api.get("/faq")
            .then(function (items) {
                $("#faq").innerHTML = items
                    .map(function (item) {
                        return (
                            '<div class="faq-item">' +
                            '<div class="faq-q">' + escapeHtml(item.question) + "</div>" +
                            '<div class="faq-a">' + escapeHtml(item.answer) + "</div>" +
                            "</div>"
                        );
                    })
                    .join("");
            })
            .catch(function (error) {
                $("#faq").innerHTML = '<p class="muted">FAQ unavailable: ' + escapeHtml(error.message) + "</p>";
            });
    }

    function loadWorkingHours() {
        api.get("/working-hours")
            .then(function (hours) {
                var rows = Object.keys(hours)
                    .map(function (day) {
                        var value = hours[day];
                        var text = value.closed ? "Closed" : value.open + " – " + value.close;
                        return '<div class="row"><span class="key">' + escapeHtml(day) + "</span><span>" + escapeHtml(text) + "</span></div>";
                    })
                    .join("");
                $("#working-hours").innerHTML = rows;
            })
            .catch(function (error) {
                $("#working-hours").innerHTML = '<p class="muted">Working hours unavailable: ' + escapeHtml(error.message) + "</p>";
            });
    }

    function loadReferenceLists() {
        loadList("/cities", "#cities", function (item) {
            return item;
        });
        loadList("/countries", "#countries", function (item) {
            return item.name;
        });
        loadList("/banks", "#banks", function (item) {
            return item.code + " — " + item.name;
        });
        loadList("/currencies", "#currencies", function (item) {
            return item;
        });
    }

    function loadList(path, selector, extractor) {
        api.get(path)
            .then(function (items) {
                var list = $(selector);
                list.innerHTML = "";
                items.forEach(function (item) {
                    var li = document.createElement("li");
                    li.textContent = extractor(item);
                    list.appendChild(li);
                });
            })
            .catch(function (error) {
                $(selector).innerHTML = '<li class="muted">Unavailable: ' + escapeHtml(error.message) + "</li>";
            });
    }

    /* ------------------------------------------------------------------ *
     * Bootstrap
     * ------------------------------------------------------------------ */

    function init() {
        $("#transfer-form").addEventListener("submit", onTransferSubmit);
        $("#amount").addEventListener("input", loadFeeEstimate);
        $("#refresh-accounts").addEventListener("click", function () {
            loadAccounts();
            loadLimits();
        });

        loadAccounts();
        loadLimits();
        loadFeeEstimate();
        loadVersion();
        loadFaq();
        loadWorkingHours();
        loadReferenceLists();
    }

    document.addEventListener("DOMContentLoaded", init);
})();
