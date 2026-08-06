import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export class CustomValidators {
  /** Ensure date is not in the future */
  static noFutureDate(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const selectedDate = new Date(control.value);
      const today = new Date();
      // Set today to end of day for fair comparison
      today.setHours(23, 59, 59, 999);
      if (selectedDate > today) {
        return { futureDate: true };
      }
      return null;
    };
  }

  /** Aadhaar validation: exactly 12 numeric digits */
  static aadhaar(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const val = control.value;
      if (!val) return null;
      if (/[^\d]/.test(val)) {
        return { nonNumericAadhaar: true };
      }
      if (val.length !== 12) {
        return { invalidAadhaarLength: true };
      }
      return null;
    };
  }

  /** Phone number validation: exactly 10 numeric digits */
  static phone(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const val = control.value;
      if (!val) return null;
      if (/[^\d]/.test(val)) {
        return { nonNumericPhone: true };
      }
      if (val.length !== 10) {
        return { invalidPhoneLength: true };
      }
      return null;
    };
  }

  /** PAN validation: 5 letters, 4 numbers, 1 letter (uppercase) */
  static pan(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const val = control.value;
      if (!val) return null;
      const panRegex = /^[A-Z]{5}[0-9]{4}[A-Z]{1}$/i;
      if (!panRegex.test(val)) {
        return { invalidPanFormat: true };
      }
      return null;
    };
  }

  /** Loan amount maximum cap: ₹2,000,000 (20 Lakhs) */
  static maxLoanAmount(max: number = 2000000): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const val = control.value;
      if (val === null || val === undefined || val === '') return null;
      const num = Number(val);
      if (num > max) {
        return { maxLoanExceeded: { max, actual: num } };
      }
      return null;
    };
  }

  /** Name validation: alphabetic characters, spaces, dots/hyphens only (no numbers/symbols) */
  static name(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const val = control.value;
      if (!val) return null;
      if (/\d/.test(val)) {
        return { containsNumbers: true };
      }
      if (!/^[a-zA-Z\s.\'-]+$/.test(val)) {
        return { invalidNameFormat: true };
      }
      return null;
    };
  }
}
