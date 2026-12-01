import type { ILoginRequest, IRegisterRequest } from "../types/auth";

export interface AuthValidationErrors {
  username?: string;
  password?: string;
  confirmPassword?: string;
}

/** Checks the required fields and maximum lengths shared by both auth forms. */
export function validateLogin(request: ILoginRequest): AuthValidationErrors {
  const errors: AuthValidationErrors = {};

  if (!request.username.trim()) {
    errors.username = "Username is required.";
  } else if (request.username.length > 100) {
    errors.username = "Username cannot exceed 100 characters.";
  }

  // Treat whitespace-only passwords as empty and keep the original value for validation.
  if (!request.password.trim()) {
    errors.password = "Password is required.";
  } else if (request.password.length > 32) {
    errors.password = "Password cannot exceed 32 characters.";
  }

  return errors;
}

/** Adds the account creation rules and checks the password confirmation. */
export function validateRegister(
  request: IRegisterRequest,
  confirmPassword: string,
): AuthValidationErrors {
  // Keep the required-field and length errors ahead of the registration rules.
  const errors = validateLogin(request);

  if (!errors.username) {
    if (request.username.length < 3) {
      errors.username = "Username must contain at least 3 characters.";
    } else if (!/^[a-zA-Z0-9._-]+$/.test(request.username)) {
      errors.username =
        "Only letters, numbers, dots, underscores and hyphens are allowed.";
    }
  }

  if (!errors.password) {
    if (request.password.length < 8) {
      errors.password = "Password must contain at least 8 characters.";
    } else if (new TextEncoder().encode(request.password).length > 72) {
      // BCrypt limits passwords to 72 bytes. Some characters use several UTF-8 bytes.
      errors.password = "Your password is too long. Try a shorter one.";
    }
  }

  if (!confirmPassword) {
    errors.confirmPassword = "Please confirm your password.";
  } else if (request.password !== confirmPassword) {
    errors.confirmPassword = "Passwords do not match.";
  }

  return errors;
}
