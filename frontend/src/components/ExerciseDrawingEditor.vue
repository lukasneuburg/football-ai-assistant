<script setup lang="ts">
import { ref } from 'vue'

type DrawingObjectType =
    | 'player'
    | 'opponent'
    | 'cone'
    | 'goal'
    | 'ball'
    | 'arrow'

interface DrawingObject {
  id: number
  type: DrawingObjectType
  x: number
  y: number
  x2?: number
  y2?: number
  number?: number
}

const objects = ref<DrawingObject[]>([])

const selectedTool = ref<DrawingObjectType | null>(null)
const selectedObjectId = ref<number | null>(null)

const nextId = ref(1)
const nextPlayerNumber = ref(1)
const nextOpponentNumber = ref(1)

const fieldWidth = 1000
const fieldHeight = 600

const draggingObjectId = ref<number | null>(null)
const draggingArrowEnd = ref<'start' | 'end' | null>(null)

const dragOffsetX = ref(0)
const dragOffsetY = ref(0)

function selectTool(tool: DrawingObjectType) {
  selectedTool.value =
      selectedTool.value === tool ? null : tool

  selectedObjectId.value = null
}

function getSvgPoint(event: MouseEvent) {
  const svg = event.currentTarget as SVGSVGElement
  const rect = svg.getBoundingClientRect()

  return {
    x: ((event.clientX - rect.left) / rect.width) * fieldWidth,
    y: ((event.clientY - rect.top) / rect.height) * fieldHeight,
  }
}

function handleFieldClick(event: MouseEvent) {
  if (!selectedTool.value) {
    return
  }

  const point = getSvgPoint(event)
  const tool = selectedTool.value

  if (tool === 'arrow') {
    objects.value.push({
      id: nextId.value++,
      type: 'arrow',
      x: point.x,
      y: point.y,
      x2: Math.min(point.x + 120, fieldWidth - 20),
      y2: point.y,
    })

    selectedObjectId.value =
        nextId.value - 1

    selectedTool.value = null
    return
  }

  const object: DrawingObject = {
    id: nextId.value++,
    type: tool,
    x: point.x,
    y: point.y,
  }

  if (tool === 'player') {
    object.number = nextPlayerNumber.value++
  }

  if (tool === 'opponent') {
    object.number = nextOpponentNumber.value++
  }

  objects.value.push(object)

  selectedObjectId.value = object.id
  selectedTool.value = null
}

function selectObject(
    event: MouseEvent,
    object: DrawingObject
) {
  event.stopPropagation()

  selectedObjectId.value = object.id

  if (selectedTool.value) {
    selectedTool.value = null
  }
}

function startDragObject(
    event: MouseEvent,
    object: DrawingObject
) {
  event.stopPropagation()

  selectedObjectId.value = object.id

  const point = getSvgPoint(event)

  draggingObjectId.value = object.id

  dragOffsetX.value = point.x - object.x
  dragOffsetY.value = point.y - object.y
}

function startDragArrowEnd(
    event: MouseEvent,
    object: DrawingObject,
    end: 'start' | 'end'
) {
  event.stopPropagation()

  selectedObjectId.value = object.id
  draggingObjectId.value = object.id
  draggingArrowEnd.value = end
}

function handleMouseMove(event: MouseEvent) {
  if (draggingObjectId.value === null) {
    return
  }

  const object = objects.value.find(
      item => item.id === draggingObjectId.value
  )

  if (!object) {
    return
  }

  const point = getSvgPoint(event)

  if (
      object.type === 'arrow' &&
      draggingArrowEnd.value
  ) {
    if (draggingArrowEnd.value === 'start') {
      object.x = point.x
      object.y = point.y
    } else {
      object.x2 = point.x
      object.y2 = point.y
    }

    return
  }

  object.x = point.x - dragOffsetX.value
  object.y = point.y - dragOffsetY.value
}

function stopDragging() {
  draggingObjectId.value = null
  draggingArrowEnd.value = null
}

function deleteSelectedObject() {
  if (selectedObjectId.value === null) {
    return
  }

  objects.value = objects.value.filter(
      object => object.id !== selectedObjectId.value
  )

  selectedObjectId.value = null
}

function clearDrawing() {
  objects.value = []
  selectedObjectId.value = null

  nextPlayerNumber.value = 1
  nextOpponentNumber.value = 1
}

function serializeDrawing() {
  return JSON.stringify({
    version: 1,
    field: 'half',
    objects: objects.value,
  })
}

function loadDrawing(drawingJson: string) {
  try {
    const drawing = JSON.parse(drawingJson)

    if (!Array.isArray(drawing.objects)) {
      return
    }

    objects.value = drawing.objects

    const playerNumbers = objects.value
        .filter(object => object.type === 'player')
        .map(object => object.number ?? 0)

    const opponentNumbers = objects.value
        .filter(object => object.type === 'opponent')
        .map(object => object.number ?? 0)

    nextPlayerNumber.value =
        playerNumbers.length > 0
            ? Math.max(...playerNumbers) + 1
            : 1

    nextOpponentNumber.value =
        opponentNumbers.length > 0
            ? Math.max(...opponentNumbers) + 1
            : 1

    nextId.value =
        objects.value.length > 0
            ? Math.max(
            ...objects.value.map(object => object.id)
        ) + 1
            : 1

    selectedObjectId.value = null
  } catch {
    console.error('Ungültige Zeichnung')
  }
}

defineExpose({
  serializeDrawing,
  loadDrawing,
  clearDrawing,
})
</script>

<template>
  <div
      class="drawing-editor"
      @mouseup="stopDragging"
      @mouseleave="stopDragging"
  >
    <!-- Toolbar -->
    <div class="drawing-toolbar">

      <button
          type="button"
          :class="{ active: selectedTool === 'player' }"
          @click="selectTool('player')"
      >
        🔵 Eigener Spieler
      </button>

      <button
          type="button"
          :class="{ active: selectedTool === 'opponent' }"
          @click="selectTool('opponent')"
      >
        🔴 Gegner
      </button>

      <button
          type="button"
          :class="{ active: selectedTool === 'cone' }"
          @click="selectTool('cone')"
      >
        🔺 Hütchen
      </button>

      <button
          type="button"
          :class="{ active: selectedTool === 'goal' }"
          @click="selectTool('goal')"
      >
        🥅 Tor
      </button>

      <button
          type="button"
          :class="{ active: selectedTool === 'ball' }"
          @click="selectTool('ball')"
      >
        ⚽ Ball
      </button>

      <button
          type="button"
          :class="{ active: selectedTool === 'arrow' }"
          @click="selectTool('arrow')"
      >
        ➡️ Pfeil
      </button>

      <button
          type="button"
          class="delete-button"
          :disabled="selectedObjectId === null"
          @click="deleteSelectedObject"
      >
        🗑️ Auswahl löschen
      </button>

      <button
          type="button"
          class="clear-button"
          @click="clearDrawing"
      >
        Alles löschen
      </button>

    </div>

    <p class="drawing-hint">
      <template v-if="selectedTool">
        Werkzeug ausgewählt – jetzt auf das Spielfeld klicken.
      </template>

      <template v-else-if="selectedObjectId !== null">
        Objekt ausgewählt – ziehen zum Verschieben.
        Beim Pfeil kannst du Anfang und Ende ziehen.
      </template>

      <template v-else>
        Werkzeug auswählen oder ein vorhandenes Objekt anklicken.
      </template>
    </p>

    <!-- Spielfeld -->
    <div class="field-container">
      <svg
          class="football-field"
          viewBox="0 0 1000 600"
          @click="handleFieldClick"
          @mousemove="handleMouseMove"
      >
        <defs>
          <marker
              id="arrowhead"
              viewBox="0 0 10 10"
              refX="9"
              refY="5"
              markerWidth="7"
              markerHeight="7"
              orient="auto"
          >
            <path
                d="M 0 0 L 10 5 L 0 10 z"
                fill="#dc2626"
            />
          </marker>
        </defs>
        <!-- Feld -->
        <rect
            x="0"
            y="0"
            width="1000"
            height="600"
            class="field"
        />

        <!-- Außenlinie -->
        <rect
            x="20"
            y="20"
            width="960"
            height="560"
            class="field-line"
        />

        <!-- Mittellinie -->
        <line
            x1="500"
            y1="20"
            x2="500"
            y2="580"
            class="field-line"
        />

        <!-- Mittelkreis -->
        <circle
            cx="500"
            cy="300"
            r="80"
            class="field-line"
        />

        <circle
            cx="500"
            cy="300"
            r="4"
            class="field-point"
        />

        <!-- Strafräume -->
        <rect
            x="20"
            y="180"
            width="150"
            height="240"
            class="field-line"
        />

        <rect
            x="830"
            y="180"
            width="150"
            height="240"
            class="field-line"
        />

        <!-- Tore -->
        <rect
            x="0"
            y="250"
            width="20"
            height="100"
            class="goal"
        />

        <rect
            x="980"
            y="250"
            width="20"
            height="100"
            class="goal"
        />

        <!-- Zeichnungsobjekte -->
        <g
            v-for="object in objects"
            :key="object.id"
            class="drawing-object"
            @click.stop="selectObject($event, object)"
        >

          <!-- Eigener Spieler -->
          <template v-if="object.type === 'player'">
            <circle
                :cx="object.x"
                :cy="object.y"
                r="24"
                class="player"
                :class="{
                selected: selectedObjectId === object.id
              }"
                @mousedown="startDragObject($event, object)"
            />

            <text
                :x="object.x"
                :y="object.y"
                class="player-number"
                @mousedown="startDragObject($event, object)"
            >
              {{ object.number }}
            </text>
          </template>

          <!-- Gegner -->
          <template v-else-if="object.type === 'opponent'">
            <circle
                :cx="object.x"
                :cy="object.y"
                r="24"
                class="opponent"
                :class="{
                selected: selectedObjectId === object.id
              }"
                @mousedown="startDragObject($event, object)"
            />

            <text
                :x="object.x"
                :y="object.y"
                class="player-number"
                @mousedown="startDragObject($event, object)"
            >
              {{ object.number }}
            </text>
          </template>

          <!-- Hütchen -->
          <template v-else-if="object.type === 'cone'">
            <polygon
                :points="`
                ${object.x},${object.y - 22}
                ${object.x - 20},${object.y + 18}
                ${object.x + 20},${object.y + 18}
              `"
                class="cone"
                :class="{
                selected: selectedObjectId === object.id
              }"
                @mousedown="startDragObject($event, object)"
            />
          </template>

          <!-- Tor -->
          <template v-else-if="object.type === 'goal'">
            <rect
                :x="object.x - 35"
                :y="object.y - 25"
                width="70"
                height="50"
                class="goal-object"
                :class="{
                selected: selectedObjectId === object.id
              }"
                @mousedown="startDragObject($event, object)"
            />
          </template>

          <!-- Ball -->
          <template v-else-if="object.type === 'ball'">
            <circle
                :cx="object.x"
                :cy="object.y"
                r="14"
                class="ball"
                :class="{
                selected: selectedObjectId === object.id
              }"
                @mousedown="startDragObject($event, object)"
            />
          </template>

          <template v-else-if="object.type === 'arrow'">
            <line
                :x1="object.x"
                :y1="object.y"
                :x2="object.x2!"
                :y2="object.y2!"
                class="arrow"
                :class="{
      selected: selectedObjectId === object.id
    }"
                marker-end="url(#arrowhead)"
                @mousedown="startDragObject($event, object)"
            />

            <!-- Startpunkt -->
            <circle
                v-if="selectedObjectId === object.id"
                :cx="object.x"
                :cy="object.y"
                r="10"
                class="arrow-handle"
                @mousedown="
      startDragArrowEnd(
        $event,
        object,
        'start'
      )
    "
            />

            <!-- Endpunkt -->
            <circle
                v-if="selectedObjectId === object.id"
                :cx="object.x2!"
                :cy="object.y2!"
                r="10"
                class="arrow-handle"
                @mousedown="
      startDragArrowEnd(
        $event,
        object,
        'end'
      )
    "
            />
          </template>

        </g>
      </svg>
    </div>

    <p class="delete-hint">
      Elemente können direkt mit der Maus verschoben werden.
      Beim Pfeil kannst du die beiden Punkte ziehen.
    </p>
  </div>
</template>

<style scoped>
.drawing-editor {
  width: 100%;
}

.drawing-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.drawing-toolbar button {
  min-height: 40px;
  padding: 0.55rem 0.85rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  background: white;
  color: #374151;
  font: inherit;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
}

.drawing-toolbar button:hover:not(:disabled) {
  background: #f3f4f6;
}

.drawing-toolbar button.active {
  border-color: #2f80ed;
  background: #eef5ff;
  color: #2f80ed;
}

.drawing-toolbar button:disabled {
  cursor: not-allowed;
  opacity: 0.45;
}

.delete-button {
  color: #b91c1c !important;
}

.clear-button {
  margin-left: auto;
}

.drawing-hint {
  margin: 0 0 0.75rem;
  color: #6b7280;
  font-size: 0.85rem;
}

.field-container {
  width: 100%;
  overflow: hidden;
  border: 1px solid #d1d5db;
  border-radius: 10px;
  background: #f3f4f6;
}

.football-field {
  display: block;
  width: 100%;
  height: auto;
  cursor: crosshair;
  user-select: none;
}

.field {
  fill: #5b9f55;
}

.field-line {
  fill: none;
  stroke: white;
  stroke-width: 4;
}

.field-point {
  fill: white;
}

.goal {
  fill: white;
  stroke: #172033;
  stroke-width: 2;
}

.drawing-object {
  cursor: grab;
}

.drawing-object:active {
  cursor: grabbing;
}

/* Eigene Spieler */

.player {
  fill: #2f80ed;
  stroke: white;
  stroke-width: 4;
}

.player.selected {
  stroke: #172033;
  stroke-width: 5;
}

/* Gegner */

.opponent {
  fill: #dc2626;
  stroke: white;
  stroke-width: 4;
}

.opponent.selected {
  stroke: #172033;
  stroke-width: 5;
}

.player-number {
  fill: white;
  font-size: 20px;
  font-weight: bold;
  text-anchor: middle;
  dominant-baseline: central;
  pointer-events: none;
}

/* Hütchen */

.cone {
  fill: #f59e0b;
  stroke: white;
  stroke-width: 3;
}

.cone.selected {
  stroke: #172033;
  stroke-width: 5;
}

/* Tor */

.goal-object {
  fill: none;
  stroke: white;
  stroke-width: 7;
}

.goal-object.selected {
  stroke: #172033;
}

/* Ball */

.ball {
  fill: white;
  stroke: #172033;
  stroke-width: 3;
}

.ball.selected {
  stroke: #2f80ed;
  stroke-width: 5;
}

/* Pfeil */

.arrow {
  stroke: #dc2626;
  stroke-width: 7;
  stroke-linecap: round;
  pointer-events: stroke;
}

.arrow.selected {
  stroke-width: 9;
}

.arrow-handle {
  fill: white;
  stroke: #172033;
  stroke-width: 3;
  cursor: grab;
}

.delete-hint {
  margin: 0.6rem 0 0;
  color: #9ca3af;
  font-size: 0.8rem;
}

@media (max-width: 700px) {
  .drawing-toolbar button {
    flex: 1 1 auto;
  }

  .clear-button {
    margin-left: 0;
  }
}
</style>