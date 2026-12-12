const showcase = document.querySelector('#showcase');
const slots = [...showcase.querySelectorAll('.slot')];
const video = showcase.querySelector('#clip');
const particleLayer = showcase.querySelector('#pixels');
const clipTitle = showcase.querySelector('#clip-title');
const clipDescription = showcase.querySelector('#clip-desc');
const clipSource = showcase.querySelector('#clip-source');
const reducedMotion = matchMedia('(prefers-reduced-motion: reduce)');

let activeSlot = slots.find(slot => slot.hasAttribute('aria-current'));

function playPreview() {
	if (reducedMotion.matches) return;

	video.muted = true;
	// Native controls remain usable if the browser blocks autoplay.
	video.play().catch(() => {});
}

function makeParticle(angle, distance, size, rotation) {
	const particle = document.createElement('span');

	particle.style.setProperty('--x', Math.cos(angle) * distance + 'px');
	particle.style.setProperty('--y', Math.sin(angle) * distance + 'px');
	particle.style.setProperty('--size', size + 'px');
	particle.style.setProperty('--angle', rotation + 'deg');

	return particle;
}

function scatterParticles(slot, pointer) {
	if (reducedMotion.matches) return;

	const layer = particleLayer.getBoundingClientRect();
	const tile = slot.querySelector('.slot-tile').getBoundingClientRect();
	const x = pointer?.clientX ?? tile.left + tile.width / 2;
	const y = pointer?.clientY ?? tile.top + tile.height / 2;

	particleLayer.style.setProperty('--origin-x', x - layer.left + 'px');
	particleLayer.style.setProperty('--origin-y', y - layer.top + 'px');

	const particleCount = 10;
	const particles = Array.from({ length: particleCount }, (_, index) => {
		const angle = index * (2 * Math.PI / particleCount);
		const tier = index % 3;

		return makeParticle(angle, 25 + tier * 11, 3 + tier * 3, index * 43 - 180);
	});

	for (const particle of particles) {
		particle.addEventListener('animationend', () => particle.remove(), { once: true });
	}

	particleLayer.replaceChildren(...particles);
}

function showClip(slot, pointer) {
	if (slot === activeSlot) return;

	const { title, desc, poster, tint, source = '' } = slot.dataset;

	activeSlot.removeAttribute('aria-current');
	slot.setAttribute('aria-current', 'true');
	activeSlot = slot;

	video.pause();
	video.poster = poster;
	video.src = slot.href;
	video.setAttribute('aria-label', title + ' gameplay');

	clipTitle.textContent = title;
	clipDescription.textContent = desc;
	clipSource.textContent = source;
	clipSource.hidden = !source;

	showcase.style.setProperty('--particle', tint);
	scatterParticles(slot, pointer);
	playPreview();
}

function slotForKey(key, index) {
	switch (key) {
		case 'ArrowLeft':
			return slots[(index + slots.length - 1) % slots.length];
		case 'ArrowRight':
			return slots[(index + 1) % slots.length];
		default:
			return /^[1-9]$/.test(key) ? slots[Number(key) - 1] : undefined;
	}
}

function hasModifier(event) {
	return event.altKey || event.ctrlKey || event.metaKey || event.shiftKey;
}

slots.forEach((slot, index) => {
	slot.addEventListener('click', event => {
		if (event.button !== 0 || hasModifier(event)) return;

		event.preventDefault();
		showClip(slot, event.detail > 0 ? event : undefined);
	});

	slot.addEventListener('keydown', event => {
		if (hasModifier(event)) return;

		const next = slotForKey(event.key, index);
		if (!next) return;

		event.preventDefault();
		next.focus();
		showClip(next);
	});
});

reducedMotion.addEventListener('change', event => {
	if (!event.matches) return;

	video.pause();
	particleLayer.replaceChildren();
});

playPreview();
