import type {Restaurant} from '../domain/Restaurant'
import type {Menu} from '../domain/Menu'


const RESTAURANT_API_BASE = import.meta.env.VITE_RESTAURANT_API || 'http://localhost:9090'


export async function getRestaurants(): Promise<Restaurant[]> {
    try {
        const response = await fetch(`${RESTAURANT_API_BASE}/api/restaurants`, {
            headers: {
                'Accept': 'application/json',
            }
        })

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        return await response.json()
    } catch (error) {
        console.error('Failed to fetch restaurants:', error)

        if (error instanceof TypeError && error.message.includes('Failed to fetch')) {
            throw new Error('Restaurant service is not running. Please start the restaurant-service on port 9091.')
        }

        throw error
    }
}

export async function getRestaurant(id: string): Promise<Restaurant | null> {
    const response = await fetch(`${RESTAURANT_API_BASE}/api/restaurants/${id}`)
    return response.json();
}

export async function getRestaurantMenu(id: string): Promise<Menu | null> {
    try {
        const response = await fetch(`${RESTAURANT_API_BASE}/api/restaurants/${id}/menu`, {
            headers: {
                'Accept': 'application/json',
            }
        })

        if (!response.ok) {
            if (response.status === 404) {
                throw new Error('Restaurant or menu not found')
            }
            throw new Error(`HTTP error! status: ${response.status}`)
        }

        return await response.json()
    } catch (error) {
        console.error('Failed to fetch menu:', error)

        if (error instanceof TypeError && error.message.includes('Failed to fetch')) {
            throw new Error('Restaurant service is not running. Please start the restaurant-service on port 9091.')
        }

        throw error
    }
}
