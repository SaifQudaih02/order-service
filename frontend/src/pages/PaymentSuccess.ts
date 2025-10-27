export function renderPaymentSuccess(sessionId: string): string {
  return `
    <div class="payment-result success">
      <h1>✅ Payment Successful!</h1>
      <p>Your order has been confirmed.</p>
      <p class="session-id">Session ID: ${sessionId}</p>
      <button id="back-home" class="btn-primary">Back to Restaurants</button>
    </div>
  `
}

export function attachSuccessHandlers(container: HTMLElement): void {
  const backBtn = container.querySelector('#back-home')
  if (backBtn) {
    backBtn.addEventListener('click', () => {
      window.location.href = '/'
    })
  }
}
