=========
SpinalDoc
=========

This is the documentation repository for
`SpinalHDL <https://github.com/SpinalHDL/SpinalHDL>`_.

It is published on
`spinalhdl.github.io/SpinalDoc-RTD <https://spinalhdl.github.io/SpinalDoc-RTD/master/index.html>`_.

There is also a Chinese version on
`spinalhdl-cn.github.io/SpinalDoc-RTD <https://spinalhdl-cn.github.io/SpinalDoc-RTD/zh_CN/index.html>`_.
This continuous localization version is maintained with the help of `Weblate <https://hosted.weblate.org/projects/spinaldoc-rtd/>`_.

You can also find the API documentation on
`spinalhdl.github.io/SpinalHDL <https://spinalhdl.github.io/SpinalHDL/dev/spinal/index.html>`_.


Runnable chapter examples
=========================

The `chapter examples <chapter-examples/README.md>`_ follow the 16 top-level
chapters. Each standalone sbt project includes a hardware design, a self-checking
Verilator simulation and a Chinese README. For example, with JDK 17, sbt,
Verilator, Make and a C++ compiler available, run:

.. code:: sh

   cd chapter-examples/02-introduction
   sbt run test

The original ``examples/`` sources are still used by the documentation.

How to build this documentation
===============================

With venv
---------

Requirements (system)

* make
* git

Create a virtual environment with pipenv (will use the Pipfile for installing the necessary packages)

.. code:: shell

   python3 -m venv .venv

then you can activate the virtual environment (in bash) and install the dependencies

.. code:: shell

   source .venv/bin/activate
   pip install -r requirements.txt

and then you can use ``make`` the usual way

.. code:: shell

   make html     # for html
   make latex    # for latex
   make latexpdf # for latex (will require latexpdf installed)
   make          # list all the available output format

all the outputs will be in docs folder (for html: docs/html)

The Chinese (zh_CN) version can be built in any output format with the
``zh-<builder>`` targets. They enable the zh_CN locale and write to a separate
``docs/zh_CN`` directory so they never clobber the English build:

.. code:: shell

   make zh-html        # HTML in Chinese      -> docs/zh_CN/html
   make zh-dirhtml     # DirHTML in Chinese   -> docs/zh_CN/dirhtml
   make zh-singlehtml  # all-in-one HTML      -> docs/zh_CN/singlehtml
   make zh-latex       # LaTeX in Chinese     -> docs/zh_CN/latex
   make zh-latexpdf    # PDF in Chinese       (requires a TeX distribution)
   make zh-epub        # EPUB in Chinese      -> docs/zh_CN/epub
   make zh             # alias for zh-html
   make zh-clean       # remove the Chinese build directory

Any Sphinx builder works as the stem (e.g. ``make zh-json``, ``make zh-man``).
Run ``make`` with no argument to list every available format.

For PDF output, Sphinx automatically selects XeLaTeX with the xeCJK / CTeX
packages for ``zh_CN``, so Chinese renders correctly out of the box (a TeX
distribution with CJK support is required, e.g. MacTeX / TeX Live, or
``tlmgr install ctex xecjk fandol latexmk`` for a minimal install):

.. code:: shell

   make zh-latexpdf  # -> docs/zh_CN/latex/SpinalHDL.pdf

.. note::

   ``zh-singlehtml`` (and the English ``singlehtml``) merges every page into one
   file. Three "cheatsheet" pages are HTML redirect stubs that immediately jump
   to a remote PDF, so opening the merged page is hijacked by the first of them.
   Prefer ``zh-html`` (one page per document) or ``zh-latexpdf`` for the cheatsheets.

The equivalent explicit form also still works:

.. code:: shell

   make -e SPHINXOPTS="-D language='zh_CN'" html # for html in Chinese


With Docker
-----------

Requirements (system):

* docker
* git

To create the custom docker image (with python and its dependencies):

.. code:: shell

   docker build -t spinaldoc-rtd .

Then to build the docs:

.. code:: shell

   docker run -it --rm -v $PWD:/docs spinaldoc-rtd

You can still run custom commands in the docker, for instance to clean:

.. code:: shell

   docker run -it --rm -v $PWD:/docs spinaldoc-rtd make clean

To build the Chinese version with Docker, pass a ``zh-`` target:

.. code:: shell

   docker run -it --rm -v $PWD:/docs spinaldoc-rtd make zh-html
   docker run -it --rm -v $PWD:/docs spinaldoc-pdf make zh-latexpdf  # Chinese PDF

It is also possible to create the custom docker image to build a pdf (heavier):

.. code:: shell

   docker build -f pdf.Dockerfile -t spinaldoc-pdf .

And to run it:

.. code:: shell

   docker run -it --rm -v $PWD:/docs spinaldoc-pdf


Native
------

Requirements (system):

* make
* git

Requirements (Python 3):

* sphinx
* sphinx-rtd-theme
* sphinxcontrib-wavedrom
* sphinx-multiversion

On macOS the wavedrom extension also needs the native ``libxcb`` / ``cairo``
libraries (pulled in by cairosvg).  Install them once with Homebrew:

.. code:: shell

   brew install libxcb

The ``make`` targets pick up the project virtualenv automatically and, on macOS,
expose the Homebrew libraries to Sphinx via the ``bin/sphinx-build`` wrapper, so
no manual ``source bin/setup_env.sh`` is needed.  After installing the
requirements you can run

.. code:: shell

   make html     # for html
   make latex    # for latex
   make latexpdf # for latex (will require latexpdf installed)
   make          # list all the available output format

The Chinese (zh_CN) version is built the same way, prefixing the builder with
``zh-`` (output goes to ``docs/zh_CN``):

.. code:: shell

   make zh-html     # for html in Chinese
   make zh-latexpdf # for pdf in Chinese (requires a TeX distribution)
   make zh-epub     # for epub in Chinese

you can create build multiple version of the doc via

.. code:: shell

   sphinx-multiversion source docs/html

in the docs/html there will be a folder with the builded doc for each branch and tag
