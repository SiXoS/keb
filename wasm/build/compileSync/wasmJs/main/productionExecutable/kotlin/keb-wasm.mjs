

import { instantiate } from './keb-wasm.uninstantiated.mjs';


const exports = (await instantiate({

})).exports;

export const {
memory,
_initialize
} = exports


