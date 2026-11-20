const element = document.querySelector("canvas");
if (!element) throw new Error("Missing demand chart.");
const canvas = element;

export const stepsPerFrame = 50;

/** @param {import("./protocol").Frame} frame */
export function isDone(frame) {
  return frame[0] >= 100000;
}

export function getParameters() {
  return Array.from(document.querySelectorAll("input[data-initial]"), (input) =>
    input instanceof HTMLInputElement ? input.valueAsNumber : NaN);
}

/** @param {string} id @param {string} value */
function text(id, value) {
  const element = document.getElementById(id);
  if (element) element.textContent = value;
}

/** @param {CanvasRenderingContext2D} context @param {HTMLCanvasElement} chart
 * @param {number[]} counts @param {number} order
 */
function draw(context, chart, counts, order) {
  const left = 66;
  const right = chart.width - 18;
  const top = 23;
  const bottom = chart.height - 55;
  const band = (right - left) / counts.length;
  const maxCount = Math.max(1, ...counts);
  const interval = Math.max(1, Math.ceil(maxCount / 5));
  const ceiling = interval * Math.ceil(maxCount / interval);
  const y = (/** @type {number} */ value) => bottom - (bottom - top) * value / ceiling;
  const x = (/** @type {number} */ index) => left + index * band;

  context.fillStyle = "#f5f8fb";
  context.fillRect(0, 0, chart.width, chart.height);
  context.font = "19px system-ui, sans-serif";
  context.textAlign = "right";
  context.textBaseline = "middle";
  for (let count = 0; count <= ceiling; count += interval) {
    context.strokeStyle = "#d8e3ec";
    context.beginPath();
    context.moveTo(left, y(count));
    context.lineTo(right, y(count));
    context.stroke();
    context.fillStyle = "#40586e";
    context.fillText(String(count), left - 9, y(count));
  }

  const width = Math.max(0.65, band * 0.82);
  counts.forEach((count, index) => {
    context.fillStyle = index === order ? "#b43e35" : "#6387a6";
    context.fillRect(x(index) + (band - width) / 2, y(count), width, bottom - y(count));
  });
  context.fillStyle = "#b43e35";
  context.fillRect(x(order) + band / 2 - 2, bottom - 4, 4, 10);

  context.textAlign = "center";
  context.fillStyle = "#40586e";
  const every = Math.max(1, Math.ceil((counts.length - 1) / Math.min(6, counts.length - 1)));
  for (let index = 0; index < counts.length - 1; index += every) {
    if (counts.length - 1 - index >= every) {
      context.fillText(String(index), x(index) + band / 2, bottom + 19);
    }
  }
  context.textAlign = "right";
  context.fillText(`≥${counts.length - 1}`, right, bottom + 19);
  context.textAlign = "center";
  context.fillText("Demand", (left + right) / 2, chart.height - 12);
}

/** @param {import("./protocol").Frame} frame @param {import("./protocol").Reference} reference */
export function render(frame, reference) {
  if (reference !== null) return;
  const painter = canvas.getContext("2d");
  if (!painter) throw new Error("Canvas is unavailable.");
  const [period, order, latest, , above, counts] = frame;
  text("period", period.toLocaleString());
  text("order", String(order));
  text("demand", typeof latest === "number" ? String(latest) : "—");
  text("above", period ? (above / Math.min(500, period)).toLocaleString(
    undefined, { style: "percent", maximumFractionDigits: 1 },
  ) : "—");
  draw(painter, canvas, counts, order);
}
