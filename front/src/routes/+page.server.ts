import { redirect } from '@sveltejs/kit';
import type { Actions } from './$types';

export const actions = {
	login: async (event) => {
		const formData = await event.request.formData();
		const email = formData.get('email');
		const password = formData.get('password');

		let response;

		try {
			response = await fetch('http://localhost:8080/api/v1/auth/login', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					email,
					password
				})
			});
		} catch {
			return { success: false };
		}

		if (!response.ok) return { success: false };

		const data = await response.json();

		event.cookies.set('access_token', data.token, {
			path: '/',
			httpOnly: true,
			sameSite: 'lax',
			priority: 'high',
			maxAge: 60 * 60 * 24,
			expires: new Date(Date.now() + 60 * 60 * 24 * 1000)
		});

		redirect(303, '/dashboard');
	}
} satisfies Actions;
