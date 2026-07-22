# Minimal makefile for Sphinx documentation
#

# You can set these variables from the command line.
SPHINXOPTS    +=
SOURCEDIR     = source
BUILDDIR      = docs

# --- Environment bootstrap ---------------------------------------------------
# conf.py requires the ``convert-wrapper`` script (bin/convert-wrapper) to be on
# $PATH and hard-exits otherwise.  Always prepend ./bin so ``make`` works without
# first running ``source bin/setup_env.sh``.
PATH := $(CURDIR)/bin:$(PATH)
export PATH

# Use the bundled wrapper as sphinx-build.  It resolves the project virtualenv
# (pinned sphinx 5.3.0 + sphinx-multiversion) when present and, on macOS, points
# dyld at Homebrew's libxcb/cairo so the wavedrom -> cairosvg -> cairocffi stack
# loads.  macOS SIP strips DYLD_* from restricted shells (the very shell make
# uses to run recipes), so exporting DYLD from the Makefile itself is unreliable
# -- a non-restricted wrapper script that sets it before exec is what works.
SPHINXBUILD  = $(CURDIR)/bin/sphinx-build

# Chinese (zh_CN) configuration used by the ``zh-*`` targets below.
# Translations live in source/locale/zh_CN and are activated by passing
# ``-D language=zh_CN`` to sphinx-build.  Chinese artefacts are written to a
# separate output directory so they never clobber the English build.
ZH_LANGUAGE   = zh_CN
ZH_BUILDDIR   = $(BUILDDIR)/$(ZH_LANGUAGE)
ZH_SPHINXOPTS = -D language=$(ZH_LANGUAGE)

# Put it first so that "make" without argument is like "make help".
help:
	@$(SPHINXBUILD) -M help "$(SOURCEDIR)" "$(BUILDDIR)" $(SPHINXOPTS) $(O)
	@echo ""
	@echo "Chinese (zh_CN) build targets:"
	@echo "  make zh-html        HTML     -> $(ZH_BUILDDIR)/html"
	@echo "  make zh-dirhtml     DirHTML  -> $(ZH_BUILDDIR)/dirhtml"
	@echo "  make zh-singlehtml  All-in-one HTML -> $(ZH_BUILDDIR)/singlehtml"
	@echo "  make zh-latex       LaTeX    -> $(ZH_BUILDDIR)/latex"
	@echo "  make zh-latexpdf    PDF (via LaTeX, needs a TeX distribution)"
	@echo "  make zh-epub        EPUB     -> $(ZH_BUILDDIR)/epub"
	@echo "  make zh             alias for zh-html"
	@echo "  make zh-clean       remove the Chinese build directory"
	@echo "  (any Sphinx builder works as the stem, e.g. zh-json, zh-man)"

.PHONY: help Makefile

# Catch-all target: route all unknown targets to Sphinx using the new
# "make mode" option.  $(O) is meant to be a shortcut for $(SPHINXOPTS).
%: Makefile
	@$(SPHINXBUILD) -M $@ "$(SOURCEDIR)" "$(BUILDDIR)" $(SPHINXOPTS) $(O)

# Chinese build targets.  ``make zh-<builder>`` runs the given Sphinx builder
# with the zh_CN locale enabled, e.g. zh-html, zh-latex, zh-latexpdf,
# zh-singlehtml, zh-epub, zh-dirhtml.  Output goes to $(ZH_BUILDDIR)/<builder>.
zh-%: Makefile
	@$(SPHINXBUILD) -M $* "$(SOURCEDIR)" "$(ZH_BUILDDIR)" $(SPHINXOPTS) $(ZH_SPHINXOPTS) $(O)

# Convenience aliases.
.PHONY: zh zh-clean
zh: zh-html

zh-clean:
	@rm -rf "$(ZH_BUILDDIR)"

# Print the resolved build environment (handy when debugging native-lib issues).
.PHONY: debug-env
debug-env:
	@echo "SPHINXBUILD=$(SPHINXBUILD)"
	@echo "PATH head=$(shell echo $$PATH | cut -d: -f1)"
	@$(SPHINXBUILD) --version
