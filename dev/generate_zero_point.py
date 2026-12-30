"""Generate the Zero Point v2 structure used by validation, JEI and construction plans."""
from collections import Counter
from pathlib import Path
import gzip
import math
import struct

ROOT = Path(__file__).resolve().parents[1]
BLOCKS = {}


def put(pos, material):
    BLOCKS[pos] = material


# Three intersecting rings, with carbon rails, transparent bands and reinforced joints.
for axis in range(3):
    for a in range(-24, 25):
        for b in range(-24, 25):
            radius = math.hypot(a, b)
            if not 22.55 <= radius < 24.5:
                continue
            for thickness in (-1, 0, 1):
                if thickness and radius < 23.45:
                    continue
                pos = list((a, b))
                pos.insert(axis, thickness)
                joint = min(abs(a), abs(b)) <= 3
                if joint:
                    material = 'obsidrax_block' if thickness else 'hyper_machine_frame'
                elif thickness == 0:
                    material = 'carbon_glass' if (abs(a) + abs(b)) % 4 < 2 else 'obsidrax_block'
                else:
                    material = 'carbon_block'
                put(tuple(pos), material)

# Six radial conduits support the chamber. Horizontal conduits carry four stabilization nodes.
for axis in range(3):
    for sign in (-1, 1):
        for distance in range(4, 24):
            pos = [0, 0, 0]
            pos[axis] = sign * distance
            put(tuple(pos), 'hyper_machine_frame')
            for side_axis in range(3):
                if side_axis == axis:
                    continue
                for side in (-1, 1):
                    support = pos.copy()
                    support[side_axis] = side
                    if distance % 3 == 0:
                        put(tuple(support), 'electromagnet')
                    elif distance % 3 == 1:
                        put(tuple(support), 'carbon_machine_frame')
        if axis != 1:
            # Large, symmetric stabilization stations with eight field coils each.
            for height in range(-3, 4):
                for width in range(-2, 3):
                    pos = [0, height, 0]
                    pos[axis] = sign * 17
                    pos[2 - axis] = width
                    if abs(height) == 3 or abs(width) == 2:
                        put(tuple(pos), 'obsidrax_block')
                    elif abs(height) == 2 or abs(width) == 1 and height == 0:
                        put(tuple(pos), 'zero_point_field_coil')
                    elif height == 0 and width == 0:
                        put(tuple(pos), 'stellar_stabilizer_assembly')
                    else:
                        put(tuple(pos), 'carbon_glass')

# Central 7-block cage, with four accessible corner apertures and a clear core.
for x in range(-3, 4):
    for y in range(-3, 4):
        for z in range(-3, 4):
            boundary = sum(abs(c) == 3 for c in (x, y, z))
            if boundary >= 2:
                put((x, y, z), 'hyper_machine_frame')
            elif boundary == 1 and (x == 0 or y == 0 or z == 0):
                put((x, y, z), 'carbon_glass')
            elif boundary == 1 and abs(x) + abs(y) + abs(z) >= 6:
                put((x, y, z), 'carbon_machine_frame')

# Leave a two-block-high doorway on the chamber's east face.
for y in (-2, -1):
    BLOCKS.pop((3, y, 1), None)

# Accessible terminals on the outside of each ring intersection.
for axis in range(3):
    for sign in (-1, 1):
        pos = [0, 0, 0]
        pos[axis] = sign * 24
        put(tuple(pos), 'machine_energy_input' if axis == 1 else 'machine_energy_output')
put((0, 0, 0), 'zero_point')

# Vanilla structure NBT, sparse so open space remains available to players.
def nbt_string(value):
    data = value.encode('utf-8')
    return struct.pack('>H', len(data)) + data


def named(kind, name, payload):
    return bytes([kind]) + nbt_string(name) + payload


def integer(value):
    return struct.pack('>i', value)


def list_payload(kind, values):
    return bytes([kind]) + integer(len(values)) + b''.join(values)


def compound(*tags):
    return b''.join(tags) + b'\0'


palette = sorted(set(BLOCKS.values()))
entries = []
for pos, material in sorted(BLOCKS.items(), key=lambda item: (item[0][1], item[0][2], item[0][0])):
    entries.append(compound(
        named(9, 'pos', list_payload(3, [integer(c + 24) for c in pos])),
        named(3, 'state', integer(palette.index(material)))))
data = compound(
    named(3, 'DataVersion', integer(3955)),
    named(9, 'size', list_payload(3, [integer(49)] * 3)),
    named(9, 'palette', list_payload(10, [
        compound(named(8, 'Name', nbt_string('crystalnexus:' + block))) for block in palette])),
    named(9, 'blocks', list_payload(10, entries)),
    named(9, 'entities', list_payload(10, [])))
path = ROOT / 'src/main/resources/data/crystalnexus/structures/zero_point_v2.nbt'
path.write_bytes(gzip.compress(named(10, '', data), mtime=0))
print(len(BLOCKS), dict(sorted(Counter(BLOCKS.values()).items())))
