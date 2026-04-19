<script lang="ts">
	import type { PageProps } from './$types';

	const { data }: PageProps = $props();
</script>

<table class="min-w-full divide-y divide-gray-200 overflow-hidden rounded-lg bg-white shadow-md">
	<thead class="bg-gray-50">
		<tr>
			<th
				scope="col"
				class="px-6 py-3 text-left text-xs font-medium tracking-wider text-gray-500 uppercase"
				>Nombre</th
			>
			<th
				scope="col"
				class="px-6 py-3 text-left text-xs font-medium tracking-wider text-gray-500 uppercase"
				>Email</th
			>
			<th
				scope="col"
				class="px-6 py-3 text-left text-xs font-medium tracking-wider text-gray-500 uppercase"
				>Rol</th
			>
		</tr>
	</thead>
	<tbody class="divide-y divide-gray-200 bg-white">
		{#each data.users as user (user.id)}
			<tr class="hover:bg-gray-100">
				<td class="px-6 py-4 text-sm whitespace-nowrap text-gray-900">{user.name}</td>
				<td class="px-6 py-4 text-sm whitespace-nowrap text-gray-900">{user.email}</td>
				<td class="px-6 py-4 text-sm whitespace-nowrap text-gray-900">{user.role.name}</td>
			</tr>
		{/each}
	</tbody>
</table>
