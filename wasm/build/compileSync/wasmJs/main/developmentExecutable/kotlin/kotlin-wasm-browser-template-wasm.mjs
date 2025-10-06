

import { instantiate } from './kotlin-wasm-browser-template-wasm.uninstantiated.mjs';
import "./custom-formatters.js"

const exports = (await instantiate({

})).exports;

export const {
memory,
_initialize
} = exports


