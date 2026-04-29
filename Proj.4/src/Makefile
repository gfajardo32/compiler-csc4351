JAVAC   = javac
JAVA    = java
LIB     = lib/prog3.jar
ANTLR   = lib/antlr-4.13.2-complete.jar
LEXER   = lib/prog1.jar
CP      = $(LIB):$(ANTLR):$(LEXER)
OUT     = out
EXAMPLES = ../Examples

ABSYN_SRC := $(shell find ../../Proj.3/prog3_skeleton_code/Absyn -name "*.java")
TC_SRC    := $(shell find ../../Proj.3/prog3_skeleton_code/Typecheck -name "*.java" ! -name "Main.java")
CG_SRC     = CodeGen/ir.java CodeGen/Visitor.java CodeGen/Emitter.java \
              CodeGen/RenamingPass.java CodeGen/LoweringPass.java \
              CodeGen/Main.java

all: $(OUT)

$(OUT):
	mkdir -p $(OUT)
	$(JAVAC) -cp "$(CP)" \
	  $(ABSYN_SRC) \
	  $(TC_SRC) \
	  $(CG_SRC) \
	  -d $(OUT)

# Compile a .g file → C code → binary → run
# Usage: make run FILE=../Examples/helloworld.g
run: all
	$(JAVA) -cp "$(OUT):$(CP)" CodeGen.Main $(FILE) > /tmp/geaux_out.c
	gcc /tmp/geaux_out.c -o /tmp/geaux_out
	/tmp/geaux_out

# Run all example programs (5 second timeout per program)
test-all: all
	@for f in $(EXAMPLES)/*.g; do \
	  echo "=== $$f ==="; \
	  $(JAVA) -cp "$(OUT):$(CP)" CodeGen.Main $$f > /tmp/geaux_out.c 2>&1 && \
	  gcc /tmp/geaux_out.c -o /tmp/geaux_out 2>&1 && \
	  (perl -e 'alarm 5; exec "/tmp/geaux_out"' || true); \
	  echo ""; \
	done

clean:
	rm -rf $(OUT)

.PHONY: all run test-all clean
