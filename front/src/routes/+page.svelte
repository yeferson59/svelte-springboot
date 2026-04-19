<script lang="ts">
</script>

<main
	class="bg-linear-gradient-to-br flex min-h-screen w-full flex-col items-center justify-center from-blue-800 to-blue-400"
>
	<section
		class="flex w-full max-w-md flex-col gap-8 rounded-xl bg-blue-700/90 px-8 py-10 text-slate-100 shadow-lg"
	>
		<h1 class="mb-2 text-center text-3xl font-extrabold tracking-tight">Iniciar Sesión</h1>
		<div class="flex flex-col items-center justify-center">
			<form method="POST" action="?/login" class="flex w-full flex-col gap-6">
				<div class="flex flex-col gap-1">
					<label for="email" class="font-medium text-slate-200">Correo electrónico</label>
					<input
						type="email"
						name="email"
						id="email"
						class="rounded-md border border-blue-400 bg-blue-900/70 px-3 py-2 text-slate-100 placeholder:text-slate-400 focus:ring-2 focus:ring-blue-300 focus:outline-none"
						placeholder="tucorreo@ejemplo.com"
					/>
				</div>
				<div class="flex flex-col gap-1">
					<label for="password" class="font-medium text-slate-200">Contraseña</label>
					<input
						type="password"
						name="password"
						id="password"
						class="rounded-md border border-blue-400 bg-blue-900/70 px-3 py-2 text-slate-100 placeholder:text-slate-400 focus:ring-2 focus:ring-blue-300 focus:outline-none"
						placeholder="••••••••"
					/>
				</div>
				<button
					type="submit"
					class="mt-2 rounded-md bg-blue-500 px-4 py-2 font-semibold text-slate-100 shadow transition-colors hover:bg-blue-600"
					>Entrar</button
				>
			</form>
		</div>
	</section>
</main>
