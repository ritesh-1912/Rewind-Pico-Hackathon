# Source this file from a shell in the repository.
export REWIND_TOOLS="${REWIND_TOOLS:-$HOME/Developer/RewindTools}"
export JAVA_HOME="$REWIND_TOOLS/jdk/Contents/Home"
export ANDROID_HOME="$REWIND_TOOLS/android"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export GRADLE_USER_HOME="$REWIND_TOOLS/gradle"
export PICO_HOME="$REWIND_TOOLS/pico"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$REWIND_TOOLS/node_modules/.bin:$PATH"
export PATH="$PATH:$HOME/.unity/bin:$HOME/trace_processor"
