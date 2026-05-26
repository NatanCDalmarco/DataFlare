import '@testing-library/jest-dom/vitest'
import { vi } from 'vitest'

Object.defineProperty(HTMLAnchorElement.prototype, 'click', {
	configurable: true,
	value: vi.fn(),
})