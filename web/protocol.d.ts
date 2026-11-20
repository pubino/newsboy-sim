export type Frame = [period: number, order: number, latest: number | null | undefined, below: number, above: number, histogram: number[]];
export type Reference = null;
export type Parameters = number[];
export type Request =
  | { type: "reset"; id: number; parameters: Parameters }
  | { type: "advance"; id: number; steps: number };
export type Reply =
  | { type: "ready" | "fatal" }
  | { type: "reset"; id: number; frame: Frame; reference: Reference }
  | { type: "advance"; id: number; frame: Frame }
  | { type: "failed"; id: number; message: string };
export interface Proxy<T> {
  toJs(options: { create_pyproxies: false }): T;
  destroy(): void;
}
export interface SimulationProxy {
  advance(steps: number): void;
  frame(): Proxy<Frame>;
  destroy(): void;
}
export interface WorkerScope {
  importScripts(url: string): void;
  location: Location;
  loadPyodide(options: { indexURL: string }): Promise<{
    FS: { writeFile(path: string, contents: string): void };
    runPython(code: string): (parameters: string) => SimulationProxy;
  }>;
  onmessage: (event: MessageEvent<Request>) => void;
  postMessage(message: Reply): void;
}
