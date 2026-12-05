# Third-Party Licenses and Credits

U Headphones is an independent local controller for Sony WH headphones and is not affiliated with or endorsed by Sony Corporation. "Sony", "WH-1000XM3", "WH-1000XM4", "WH-1000XM5", "WH-1000XM6", "WH-CH720N", and "ULT WEAR" are trademarks of Sony Corporation.

---

## Protocol Research & Credits

U Headphones implements the Sony Bluetooth MDR v1 and v2 wire protocols from scratch in Kotlin. No source code was copied from third-party projects; protocol opcodes, framing, and device capability mappings were researched and cross-checked with gratitude against the following open-source projects:

- **[Sony Device Center](https://github.com/marconvcm/sony-device-center)** by Marco VCM (MIT License) — primary reference for MDR v1/v2 framing, device profiles, WH-1000XM4/XM5/XM6/CH720N/ULT WEAR noise control layouts, battery opcodes, and Speak-to-Chat commands.
- **[SonyHeadphonesClient](https://github.com/Plutoberth/SonyHeadphonesClient)** by Plutoberth (MIT License) — foundational reverse-engineering of Sony MDR v1 framing, constants, and NC/ASM serialization.
- **[Gadgetbridge](https://codeberg.org/Freeyourgadget/Gadgetbridge)** by Freeyourgadget contributors (AGPL-3.0) — cross-referenced for WH-1000XM4 MDR v1 noise-control behavior and verification (no Gadgetbridge code is included in this repository).

---

## Design Reference

- **Atmospheric Glass Design System** (`google-labs-code/design.md`, Apache License 2.0) — inspired the translucent frosted-glass elevation hierarchy, light-refracting bevel borders, 8dp spatial grid, and Inter typography treatment.

---

## Bundled Dependencies & Assets

### 1. AndroidX, Jetpack Compose, and Kotlin Standard Library
- **Components:** `androidx.compose.*`, `androidx.activity:activity-compose`, `androidx.compose.material3:material3`, Kotlin stdlib & Coroutines
- **License:** [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)

### 2. Inter Font (`app/src/main/res/font/inter_variable.ttf`)
- **Project:** [Inter](https://github.com/rsms/inter)
- **License:** SIL Open Font License, Version 1.1 (OFL-1.1)

```text
Copyright 2020 The Inter Project Authors (https://github.com/rsms/inter)

This Font Software is licensed under the SIL Open Font License, Version 1.1.
This license is copied below, and is also available with a FAQ at:
https://scripts.sil.org/OFL


-----------------------------------------------------------
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007
-----------------------------------------------------------

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide
development of collaborative font projects, to support the font creation
efforts of academic and linguistic communities, and to provide a free and
open framework in which fonts may be shared and improved in partnership
with others.

The OFL allows the licensed fonts to be used, studied, modified and
redistributed freely as long as they are not sold by themselves. The
fonts, including any derivative works, can be bundled, embedded,
redistributed and/or sold with any software provided that any reserved
names are not used by derivative works. The fonts and derivatives,
however, cannot be released under any other type of license. The
requirement for fonts to remain under this license does not apply
to any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright
Holder(s) under this license and clearly marked as such. This may
include source files, build scripts and documentation.

"Reserved Font Name" refers to any names specified as such after the
copyright statement(s).

"Original Version" refers to the collection of Font Software components as
distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to, deleting,
or substituting -- in part or in whole -- any of the components of the
Original Version, by changing formats or by porting the Font Software to a
new environment.

"Author" refers to any designer, engineer, programmer, technical
writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining
a copy of the Font Software, to use, study, copy, merge, embed, modify,
redistribute, and sell modified and unmodified copies of the Font
Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components,
in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled,
redistributed and/or sold with any software, provided that each copy
contains the above copyright notice and this license. These can be
included either as stand-alone text files, human-readable headers or
in the appropriate machine-readable metadata fields within text or
binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font
Name(s) unless explicit written permission is granted by the corresponding
Copyright Holder. This restriction only applies to the primary font name as
presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font
Software shall not be used to promote, endorse or advertise any
Modified Version, except to acknowledge the contribution(s) of the
Copyright Holder(s) and the Author(s) or with their explicit written
permission.

5) The Font Software, modified or unmodified, in part or in whole,
must be distributed entirely under this license, and must not be
distributed under any other license. The requirement for fonts to
remain under this license does not apply to any document created
using the fonts or their derivatives.

TERMINATION
This license becomes null and void if any of the above conditions are
not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT
OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL THE
COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR CONSEQUENTIAL
DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
FROM, OUT OF THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM
OTHER DEALINGS IN THE FONT SOFTWARE.
```
