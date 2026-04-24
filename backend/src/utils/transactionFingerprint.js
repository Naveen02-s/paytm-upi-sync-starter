const crypto = require("crypto");

function createTransactionFingerprint({
  senderName,
  amount,
  transactionId,
  receivedAt,
  provider,
}) {
  const normalized = [
    provider || "paytm",
    transactionId || "",
    (senderName || "").trim().toLowerCase(),
    Number(amount || 0).toFixed(2),
    new Date(receivedAt).toISOString(),
  ].join("|");

  return crypto.createHash("sha256").update(normalized).digest("hex");
}

module.exports = { createTransactionFingerprint };

