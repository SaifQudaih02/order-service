import { Order } from '../domain/Order';

export function renderOrderStatus(order: Order): string {
    if (order.state === 'REJECTED' && order.rejectionReason) {
        return `
            <div class="order-status rejected">
                <h3>Order Rejected</h3>
                <p class="rejection-reason">
                    <strong>Reason:</strong> ${order.rejectionReason}
                </p>
                <p>You can adjust your order and try again.</p>
            </div>
        `;
    }
    
    return `<div class="order-status">${order.status}</div>`;
}
