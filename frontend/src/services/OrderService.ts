import type { Order, CreateOrderRequest, AddDishRequest } from '../domain/Order'

const SERVER_URL = "http://localhost:9090/api/";
const ORDER_URL = SERVER_URL + "orders";

export async function createOrder(orderRequest: CreateOrderRequest): Promise<Order | null> {
    try {
        const response = await fetch(ORDER_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(orderRequest)
        });

        if (response.ok) {
            return await response.json();
        } else {
            console.error('Failed to create order:', response.status, response.statusText);
            return null;
        }
    } catch (error) {
        console.error('Error creating order:', error);
        return null;
    }
}

export async function addDishToOrder(orderId: string, dishRequest: AddDishRequest): Promise<{ success: boolean, error?: string }> {
    try {
        const response = await fetch(`${ORDER_URL}/${orderId}/dishes`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(dishRequest)
        });

        if (response.ok) {
            return { success: true };
        } else {
            let errorMsg = 'Unknown error';
            try {
                const errorData = await response.json();
                errorMsg = errorData.message || JSON.stringify(errorData);
            } catch (e) {
                errorMsg = response.statusText;
            }
            console.error('Failed to add dish:', errorMsg);
            return { success: false, error: errorMsg };
        }
    } catch (error) {
        console.error('Error adding dish to order:', error);
        return { success: false, error: String(error) };
    }
}

export async function getOrder(orderId: string): Promise<Order | null> {
    try {
        const response = await fetch(`${ORDER_URL}/${orderId}`);
        
        if (response.ok) {
            return await response.json();
        } else {
            console.error('Failed to get order:', response.status, response.statusText);
            return null;
        }
    } catch (error) {
        console.error('Error getting order:', error);
        return null;
    }
}