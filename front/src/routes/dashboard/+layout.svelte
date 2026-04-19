<script lang="ts">
	import type { LayoutProps } from './$types';

	let { children }: LayoutProps = $props();
</script>

<div class="flex min-h-screen flex-col bg-linear-to-br from-blue-100 via-green-50 to-green-100">
	<header class="flex items-center justify-between bg-blue-700 p-4 text-white shadow">
		<h1 class="text-2xl font-bold">Dashboard</h1>
	</header>
	<main class="flex-1 p-6">
		{@render children()}
	</main>
</div>
