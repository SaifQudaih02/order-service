import type {Restaurant} from '../domain/Restaurant'
import type {Menu} from '../domain/Menu'


const SERVER_URL = "http://localhost:9090/api/";
const RESTAURANT_URL = SERVER_URL + "restaurants";
const MENU_URL = `${SERVER_URL}menus`;


export async function getRestaurants(): Promise<Restaurant[]> {
    const response = await fetch(RESTAURANT_URL);
    if (response.ok) {
        return (response.json());
    }
    return Promise.resolve([])
}

export async function getRestaurant(id: string): Promise<Restaurant | null> {
    const response = await fetch(`${RESTAURANT_URL}${id}`)

    return response.json();
}

export async function getRestaurantMenu(id: string): Promise<Menu | null> {
    const response = await fetch(`${MENU_URL}/${id}`);
    if (response.ok) {
        const data = await response.json();
        return data || null;
    }
    return null;
}
