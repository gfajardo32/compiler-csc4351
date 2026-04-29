# Compiler and runtime commands
JAVAC   = javac
JAVA    = java

# The three jars our code depends on - CP is the full classpath
LIB     = lib/prog3.jar
ANTLR   = lib/antlr-4.13.2-complete.jar
LEXER   = lib/prog1.jar
CP      = $(LIB):$(ANTLR):$(LEXER)

OUT      = out
EXAMPLES = ../Examples

# $(shell ...) runs a bash command - these end up as lists of .java file paths
# We grab Absyn and Typecheck from Proj.3 since Proj.4 reuses them
ABSYN_SRC := $(shell find ../../Proj.3/prog3_skeleton_code/Absyn -name "*.java")
TC_SRC    := $(shell find ../../Proj.3/prog3_skeleton_code/Typecheck -name "*.java" ! -name "Main.java")

# Proj.4's own source files
CG_SRC     = CodeGen/ir.java CodeGen/Visitor.java CodeGen/Emitter.java \
              CodeGen/RenamingPass.java CodeGen/LoweringPass.java \
              CodeGen/Main.java

# Default target - compiles everything into out/ in one javac call
all: $(OUT)

$(OUT):
	mkdir -p $(OUT)
	# All three source groups compiled together so cross-package references resolve
	$(JAVAC) -cp "$(CP)" \
	  $(ABSYN_SRC) \
	  $(TC_SRC) \
	  $(CG_SRC) \
	  -d $(OUT)

# Runs a single file. Usage: make run FILE=../Examples/helloworld.g
# Depends on "all" so it always builds before running
run: all
	# Step 1: run our compiler, redirect C output to a temp file
	$(JAVA) -cp "$(OUT):$(CP)" CodeGen.Main $(FILE) > /tmp/geaux_out.c
	# Step 2: compile that C into a binary
	gcc /tmp/geaux_out.c -o /tmp/geaux_out
	# Step 3: run it
	/tmp/geaux_out

# Runs every .g file in Examples/ with a 5 second timeout each
test-all: all
	@for f in $(EXAMPLES)/*.g; do \
	  echo "=== $$f ==="; \
	  $(JAVA) -cp "$(OUT):$(CP)" CodeGen.Main $$f > /tmp/geaux_out.c 2>&1 && \
	  gcc /tmp/geaux_out.c -o /tmp/geaux_out 2>&1 && \
	  (timeout 2 /tmp/geaux_out || true); \
	  echo ""; \
	done

# Deletes all compiled files so next "make" starts fresh
clean:
	rm -rf $(OUT)

# Tells make these are not real files - always run these targets even if a file
# with the same name exists
.PHONY: all run test-all clean