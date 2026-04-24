const mongoose = require("mongoose");

const transactionSchema = new mongoose.Schema(
  {
    user: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
      index: true,
    },
    senderName: {
      type: String,
      required: true,
      trim: true,
    },
    amount: {
      type: Number,
      required: true,
      min: 0,
    },
    transactionId: {
      type: String,
      default: null,
      trim: true,
    },
    provider: {
      type: String,
      default: "paytm",
      trim: true,
    },
    source: {
      type: String,
      enum: ["notification", "sms", "manual"],
      default: "notification",
    },
    receivedAt: {
      type: Date,
      required: true,
      index: true,
    },
    fingerprint: {
      type: String,
      required: true,
    },
    rawMessage: {
      type: String,
      default: "",
    },
    metadata: {
      type: mongoose.Schema.Types.Mixed,
      default: {},
    },
  },
  {
    timestamps: true,
  },
);

transactionSchema.index({ user: 1, fingerprint: 1 }, { unique: true });
transactionSchema.index(
  { user: 1, transactionId: 1 },
  {
    unique: true,
    partialFilterExpression: {
      transactionId: { $type: "string", $ne: "" },
    },
  },
);

module.exports = mongoose.model("Transaction", transactionSchema);

