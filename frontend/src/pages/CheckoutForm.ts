export interface CheckoutFormData {
  name: string
  email: string
  street: string
  number: string
  city: string
  postalCode: string
  country: string
}

export function renderCheckoutForm(): string {
  return `
    <div class="checkout-form-container">
      <h2>📦 Delivery Information</h2>
      <form id="checkout-form" class="checkout-form">
        <div class="form-group">
          <label for="customer-name">Full Name *</label>
          <input type="text" id="customer-name" name="name" required placeholder="John Doe" />
        </div>

        <div class="form-group">
          <label for="customer-email">Email Address *</label>
          <input type="email" id="customer-email" name="email" required placeholder="john@example.com" />
        </div>

        <h3>🏠 Delivery Address</h3>

        <div class="form-row">
          <div class="form-group">
            <label for="address-street">Street *</label>
            <input type="text" id="address-street" name="street" required placeholder="Main Street" />
          </div>
          <div class="form-group form-group-small">
            <label for="address-number">Number *</label>
            <input type="text" id="address-number" name="number" required placeholder="123" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="address-city">City *</label>
            <input type="text" id="address-city" name="city" required placeholder="Antwerp" />
          </div>
          <div class="form-group">
            <label for="address-postal">Postal Code *</label>
            <input type="text" id="address-postal" name="postalCode" required placeholder="2000" />
          </div>
        </div>

        <div class="form-group">
          <label for="address-country">Country *</label>
          <input type="text" id="address-country" name="country" required value="Belgium" />
        </div>

        <div class="form-actions">
          <button type="button" id="cancel-checkout" class="btn-secondary">Cancel</button>
          <button type="submit" id="submit-checkout" class="btn-primary">Continue to Payment</button>
        </div>
      </form>
    </div>
  `
}

export function attachCheckoutFormHandlers(
  container: HTMLElement,
  onSubmit: (data: CheckoutFormData) => void,
  onCancel: () => void
): void {
  const form = container.querySelector<HTMLFormElement>('#checkout-form')
  const cancelBtn = container.querySelector('#cancel-checkout')

  if (form) {
    form.addEventListener('submit', (e) => {
      e.preventDefault()

      const formData = new FormData(form)
      const data: CheckoutFormData = {
        name: formData.get('name') as string,
        email: formData.get('email') as string,
        street: formData.get('street') as string,
        number: formData.get('number') as string,
        city: formData.get('city') as string,
        postalCode: formData.get('postalCode') as string,
        country: formData.get('country') as string,
      }

      onSubmit(data)
    })
  }

  if (cancelBtn) {
    cancelBtn.addEventListener('click', onCancel)
  }
}
