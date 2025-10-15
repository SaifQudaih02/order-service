import type {Restaurant} from '../domain/Restaurant'
import type {Menu} from '../domain/Menu'


const SERVER_URL = "http://localhost:9090/api/";
const RESTAURANT_URL = SERVER_URL + "restaurants";



export async function getRestaurants(): Promise<Restaurant[]> {
    const response = await fetch(RESTAURANT_URL);
    if (response.ok) {
        return (response.json());
    }
    // Throw error instead of returning empty array
    throw new Error(`Failed to fetch restaurants: ${response.status} ${response.statusText}`)
}

export async function getRestaurant(id: string): Promise<Restaurant | null> {
    const response = await fetch(`${RESTAURANT_URL}${id}`)

    return response.json();
}

export async function getRestaurantMenu(id: string): Promise<Menu | null> {
    const response = await fetch(`${RESTAURANT_URL}/${id}/menu`);
    if (response.ok) {
        const data = await response.json();
        return data || null;
    }
    return null;
}
