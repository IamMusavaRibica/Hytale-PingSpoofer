A Hytale plugin for server admins who want to customize ping numbers on the player list.

Commands:

- `/fakeping setformula <formula>` Set the formula, see below for examples. Do not add spaces!
- `/fakeping test` Apply your formula on various numbers from 1 to 3000.

The command is hidden from players without permissions to use /fakeping

In the formula, x is the input ping variable. For example, `(x+5)^2` is a quadratic function of the ping. 
You probably want to scale down the ping, but keep it higher for players with actually bad connections. 
In that case you can use an exponential, such as `x^0.7`. The final result is always rounded 
to closest integer; use floor or ceil if you want. Modulo operator is `%`. For pure chaos you can use `1000*random()`, 
random returns a random number between 0 and 1. There are `pi` and `e` constants as well.

All available functions: ceil, floor, round, abs, sin, cos, tan, acos, asin, atan, sinh, coh, tanh, ln, log (base 10), random.