import type { LayoutServerLoad } from './$types';
import { redirect } from '@sveltejs/kit';

interface User {
	id: string;
	name: string;
	email: string;
	role: {
		id: number;
		name: string;
	};
}

export const load: LayoutServerLoad = async ({ cookies, fetch }) => {
	const accessToken = cookies.get('access_token');

	if (!accessToken) {
		return redirect(307, '/');
	}

	const response = await fetch('http://localhost:8080/api/v1/users', {
		headers: {
			Authorization: `Bearer ${accessToken}`
		}
	});

	if (!response.ok) {
		return redirect(307, '/');
	}

	const users: User[] = await response.json();

	return {
		users
	};
};
