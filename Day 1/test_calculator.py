from calculator import add, multiply, calculate_distance, jump_forward, jump_backwards, jump, Sprite


# add
def test_add_positive():
    assert add(5, 88) == 93

def test_add_negative():
    assert add(-3, -7) == -10

def test_add_zero():
    assert add(0, 4) == 4


# multiply
def test_multiply_positive():
    assert multiply(5, 88) == 440

def test_multiply_with_zero():
    assert multiply(7, 0) == 0

def test_multiply_negative():
    assert multiply(-2, 3) == -6


# calculate_distance
def test_calculate_distance():
    assert calculate_distance(Sprite(45), Sprite(10)) == 35

def test_calculate_distance_same_position():
    assert calculate_distance(Sprite(20), Sprite(20)) == 0


# jump_forward
def test_jump_forward_returns_new_distance():
    sprite = Sprite(45)
    assert jump_forward(sprite, 10) == 55

def test_jump_forward_updates_sprite():
    sprite = Sprite(45)
    jump_forward(sprite, 10)
    assert sprite.distance == 55


# jump_backwards
def test_jump_backwards_returns_new_distance():
    sprite = Sprite(45)
    assert jump_backwards(sprite, 10) == 35

def test_jump_backwards_updates_sprite():
    sprite = Sprite(45)
    jump_backwards(sprite, 10)
    assert sprite.distance == 35


# jump
def test_jump_positive_moves_forward():
    sprite = Sprite(45)
    jump(sprite, 10)
    assert sprite.distance == 55

def test_jump_negative_moves_backwards():
    sprite = Sprite(45)
    jump(sprite, -10)
    assert sprite.distance == 35


# test runner
if __name__ == "__main__":
    tests = [f for name, f in list(globals().items()) if name.startswith("test_") and callable(f)]
    passed = 0
    print()
    for test in tests:
        try:
            test()
            print(f"PASS  {test.__name__}")
            passed += 1
        except AssertionError:
            print(f"FAIL  {test.__name__}")
        except Exception as e:
            print(f"ERROR {test.__name__}: {type(e).__name__}: {e}")
    print(f"\n{passed}/{len(tests)} tests passed")
