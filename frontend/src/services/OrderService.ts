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

export async function addDishToOrder(orderId: string, dishRequest: AddDishRequest): Promise<boolean> {
    try {
        const response = await fetch(`${ORDER_URL}/${orderId}/dishes`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(dishRequest)
        });

        return response.ok;
    } catch (error) {
        console.error('Error adding dish to order:', error);
        return false;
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