# JAudioOut

JAudioOut — a subprogram for running audio in 18 formats.

Supported formats:
`aac`, `m4a`, `opus`, `mp3`, `ogg`, `flac`, `alac`, `dsf`, `dff`, `wav`, `aiff`, `bwf`, `ec3`, `thd`, `mlp`, `dts`, `awb`, `arm`

## Requirements

- **FFmpeg** must be installed separately. JAudioOut does not bundle FFmpeg.

## FFmpeg setup

Download FFmpeg from https://ffmpeg.org/download.html and place the executable
in the correct directory:

- **Windows**: `lib_ffmpeg\windows_ffmpeg\bin\ffmpeg.exe`
- **Linux / Android (Termux)**: `lib_ffmpeg/linux_ffmpeg/bin/ffmpeg`

> **Warning:** The folder names must be exactly `lib_ffmpeg`, `windows_ffmpeg`,
> and `linux_ffmpeg` (case-sensitive on Linux). The `lib_ffmpeg` folder must be
> placed in the same directory as the `Load` file (the main program launcher).

Make sure the executable has permission to run (`chmod +x ffmpeg` on Linux).

## Usage

Launch the main program (JGTC) and use the JAudioOut subroutine to play audio files in any of the supported formats.

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

The MIT License applies to the source code only.

## Third-Party Licenses

This project uses **FFmpeg**, which is not bundled and must be installed separately.
FFmpeg is licensed under the LGPL/GPL depending on the build. See https://ffmpeg.org/legal.html for details.