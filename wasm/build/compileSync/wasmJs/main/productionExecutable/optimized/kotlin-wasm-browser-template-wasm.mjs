

import { instantiate } from './kotlin-wasm-browser-template-wasm.uninstantiated.mjs';


const exports = (await instantiate({

})).exports;

export const {
memory,
_initialize
} = exports


