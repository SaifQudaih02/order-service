export function renderPaymentCancel(): string {
  return `
    <div class="payment-result cancel">
      <h1>❌ Payment Cancelled</h1>
      <p>Your payment was cancelled. No charges were made.</p>
      <button id="back-home" class="btn-primary">Back to Restaurants</button>
    </div>
  `
}

export function attachCancelHandlers(container: HTMLElement): void {
  const backBtn = container.querySelector('#back-home')
  if (backBtn) {
    backBtn.addEventListener('click', () => {
      window.location.href = '/'
    })
  }
}
