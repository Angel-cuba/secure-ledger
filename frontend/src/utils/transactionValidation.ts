export interface TransactionFormData {
  amount: string;
  currency: string;
  description: string;
  counterpartyIban: string;
}

export type TransactionValidationErrors = Partial<
  Record<keyof TransactionFormData, string>
>;

// Use the browser's currency list for immediate feedback. The API checks the code on submission.
const supportedCurrencies = new Set(Intl.supportedValuesOf("currency"));

export function normalizeCurrency(value: string): string {
  return value.trim().toUpperCase();
}

export function normalizeIban(value: string): string {
  return value.replace(/\s+/g, "").toUpperCase();
}

/**
 * Checks the general format and checksum of an already-normalized IBAN.
 * The API also checks country-specific formats.
 */
function isValidNormalizedIban(iban: string): boolean {
  if (!/^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$/.test(iban)) {
    return false;
  }

  // Move the country code and check digits to the end for the checksum calculation.
  const rearranged = iban.slice(4) + iban.slice(0, 4);

  // The checksum treats letters as numbers from A = 10 to Z = 35.
  const digits = rearranged.replace(/[A-Z]/g, (letter) =>
    String(letter.charCodeAt(0) - 55),
  );

  // The converted IBAN can exceed Number's safe integer range. BigInt keeps the checksum exact.
  return BigInt(digits) % 97n === 1n;
}

/** Returns the first validation message for each invalid field. */
export function validateTransaction(
  form: TransactionFormData,
): TransactionValidationErrors {
  const errors: TransactionValidationErrors = {};

  const amount = form.amount.trim();
  const currency = normalizeCurrency(form.currency);
  const iban = normalizeIban(form.counterpartyIban);

  if (!amount) {
    errors.amount = "Amount is required.";
  } else if (/^-?\d+,\d+$/.test(amount)) {
    errors.amount = "Use a decimal point instead of a comma.";
  } else if (!/^-?\d+(\.\d+)?$/.test(amount)) {
    errors.amount = "Enter a valid numeric amount.";
  } else if (Number(amount) <= 0) {
    errors.amount = "Amount must be greater than zero.";
  } else {
    // Count digits in the original text so trailing decimal zeros count toward the API limit.
    const [integerPart = "", decimalPart = ""] = amount.split(".");

    if (integerPart.length > 15) {
      errors.amount = "Amount cannot exceed 15 integer digits.";
    } else if (decimalPart.length > 4) {
      errors.amount = "Amount cannot have more than 4 decimal places.";
    }
  }

  if (!currency) {
    errors.currency = "Currency is required.";
  } else if (!/^[A-Z]{3}$/.test(currency)) {
    errors.currency = "Enter a three-letter currency code, such as EUR.";
  } else if (!supportedCurrencies.has(currency)) {
    errors.currency = "Currency code is not supported.";
  }

  if (!form.description.trim()) {
    errors.description = "Description is required.";
  } else if (form.description.includes("\0")) {
    // PostgreSQL rejects null characters in strings.
    errors.description = "Description must not contain a null character.";
  } else if (form.description.length > 500) {
    errors.description = "Description cannot exceed 500 characters.";
  }

  // Counterparty IBAN

  if (!iban) {
    errors.counterpartyIban = "Counterparty IBAN is required.";
  } else if (iban.length < 15 || iban.length > 34) {
    errors.counterpartyIban = "IBAN must contain between 15 and 34 characters.";
  } else if (!/^[A-Z]{2}[0-9]{2}[A-Z0-9]+$/.test(iban)) {
    errors.counterpartyIban =
      "IBAN must begin with two country letters followed by two check digits.";
  } else if (!isValidNormalizedIban(iban)) {
    errors.counterpartyIban =
      "Invalid IBAN checksum. Please check the account details.";
  }

  return errors;
}
