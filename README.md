# JavaFX Fish Simulation

An interactive desktop aquarium built with JavaFX. The current development branch, `ECS_#33`, uses an Entity–Component–System structure to animate fish and bubbles and let fish respond to food.

![Aquarium demonstration](https://github.com/user-attachments/assets/3c0c5256-a54f-4c06-9761-1fe992b2cc79)

## Try the aquarium

Requirements: JDK 24 or newer. The first run also needs internet access to download Maven and JavaFX dependencies. Maven itself is provided by the wrapper.

On Windows PowerShell:

```powershell
.\run.ps1
```

On Linux or macOS with JDK 24 selected:

```bash
./mvnw clean javafx:run
```

See [the running guide](docs/RUNNING.md) for IDE instructions and troubleshooting.

## Controls

- Click in the water to drop food. Nearby fish turn toward it and consume it on contact.
- Use **Añadir pez** to add a fish near the center of the visible aquarium.
- Use **Pause / Play** to stop or resume the simulation.
- Use **Reiniciar** to restore the initial population and clear dropped food.
- Use **Show Boxes / Hide Boxes** to display collision shapes for debugging.
- Resize the window to change the visible aquarium area.

The aquarium starts with fish and bubbles already present. The food interaction is part of the ECS development branch; the `master` branch still contains the earlier overview and implementation.

## Development and verification

The simulation separates entity data from systems for movement, steering, boundary handling, food interaction, rendering, and collision debugging. `Transform` stores each entity's position and scale. The simulation currently targets a small desktop aquarium; it does not claim support for thousands of entities or full physical collisions between fish.

Run the unit tests and build checks:

```powershell
.\run.ps1 clean verify
```

The repository includes a `Verify` workflow for pushes and pull requests, plus a desktop packaging workflow for Windows, Linux, and macOS. Desktop release artifacts have not yet been verified end to end. See [the implementation plan](docs/IMPLEMENTATION_PLAN.md) for remaining work and acceptance criteria.

## Project branches

| Branch | Focus | Status |
| --- | --- | --- |
| [`version-1`](../../tree/version-1) | Composition and Strategy | Earlier complete experiment |
| [`quantum_experiment`](../../tree/quantum_experiment) | ANU quantum random numbers, based on version 1 | Earlier experiment |
| [`ECS_#33`](../../tree/ECS_%2333) | ECS and interactive aquarium | In development |

Quantum randomness is an experiment on a separate branch. The current ECS aquarium uses Java random values for initialization and does not call the quantum API.

## License

MIT. See [LICENSE](LICENSE).
