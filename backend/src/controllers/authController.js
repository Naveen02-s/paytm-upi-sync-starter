const User = require("../models/User");
const Transaction = require("../models/Transaction");
const { ApiError } = require("../utils/apiError");
const {
  createPasswordHash,
  createToken,
  verifyPassword,
} = require("../services/authService");

function sanitizeUser(user) {
  return {
    id: user._id,
    name: user.name,
    email: user.email,
  };
}

async function signup(req, res, next) {
  try {
    const { name, email, password } = req.body;

    const existingUser = await User.findOne({ email: email.toLowerCase() });
    if (existingUser) {
      throw new ApiError(409, "Email is already in use");
    }

    const passwordHash = await createPasswordHash(password);

    const user = await User.create({
      name,
      email: email.toLowerCase(),
      passwordHash,
    });

    const token = createToken(user);

    res.status(201).json({
      token,
      user: sanitizeUser(user),
    });
  } catch (error) {
    next(error);
  }
}

async function login(req, res, next) {
  try {
    const { email, password } = req.body;
    const user = await User.findOne({ email: email.toLowerCase() });

    if (!user) {
      throw new ApiError(401, "Invalid email or password");
    }

    const isValid = await verifyPassword(password, user.passwordHash);

    if (!isValid) {
      throw new ApiError(401, "Invalid email or password");
    }

    const token = createToken(user);

    res.json({
      token,
      user: sanitizeUser(user),
    });
  } catch (error) {
    next(error);
  }
}

async function me(req, res, next) {
  try {
    const user = await User.findById(req.auth.sub);

    if (!user) {
      throw new ApiError(404, "User not found");
    }

    res.json({
      user: sanitizeUser(user),
    });
  } catch (error) {
    next(error);
  }
}

async function deleteAccount(req, res, next) {
  try {
    const userId = req.auth.sub;

    await Transaction.deleteMany({ user: userId });
    await User.findByIdAndDelete(userId);

    res.json({
      message: "Account and transaction data deleted",
    });
  } catch (error) {
    next(error);
  }
}

module.exports = {
  signup,
  login,
  me,
  deleteAccount,
};
