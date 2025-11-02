import type { Order } from '../domain/Order';

export function renderOrderStatus(order: Order): string {
    const status = order.orderStatus || (order as any).state || 'Unknown';
    
    if (status === 'REJECTED') {
        return `
            <div class="order-status rejected">
                <strong>Status:</strong> Rejected
                ${order.rejectionReason ? `
                    <br/>
                    <strong>Reason:</strong> ${order.rejectionReason}
                ` : ''}
            </div>
        `;
    }
    
    return `<div class="order-status">${status}</div>`;
}
