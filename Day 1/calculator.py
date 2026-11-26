

def add(a, b):
    return a + b

def multiply(a, b):
    return a * b

def calculate_distance(sprite_1, sprite_2):
    return sprite_1.distance - sprite_2.distance

def jump_forward(sprite, distance):
    sprite.distance = sprite.distance + distance
    return sprite.distance

def jump_backwards(sprite, distance):
    sprite.distance = sprite.distance + distance
    return sprite.distance

def jump(sprite, distance):
    if distance > 0:
        sprite.distance = jump_forward()
    else:
        sprite.distance = jump_backwards()

class Sprite:
    def __init__(self, distance):
        self.distance = distance
        
a = 5
b = 88

spirte1 = Sprite(45)
spirte2 = Sprite(10)

result = add(a,b)
# result = multiply(a,b)
# result = calculate_distance(spirte1,spirte2)
# result = jump_forward(spirte1,b)
# result = jump_backwards(spirte2,b)
# result = jump(spirte1,b)

print(result)
