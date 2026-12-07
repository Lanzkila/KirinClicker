# KirinClicker for Windows

This directory is reserved for the Windows desktop application for PCs and laptops.

The Windows edition is a separate application target in this repository. It must not be mixed into the Android Gradle modules or change Android runtime behavior.

## Project status

**Planning only.** No Windows application source, installer, or executable has been created yet.

## Documentation

- [Windows roadmap](../docs/windows-roadmap.md)
- [Windows development guide](../docs/windows-development-guide.md)

Read both documents before adding Windows source code. All Windows-specific architecture decisions, implementation instructions, test requirements, and roadmap status belong in `docs/`.

## Planned source layout

The exact project names and framework will be selected in the foundation phase. The intended separation is:

```text
windows/
├── README.md
├── src/
│   └── <Windows application project>/
├── tests/
│   └── <Windows test project>/
└── packaging/
    └── <installer and packaging assets>/
```

Do not create placeholder application code or claim Windows support until the Windows build, interaction tests, and packaging checks have been completed.
