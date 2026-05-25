FROM openjdk:21-rc-jdk-slim-bookworm

# Includes native dependencies for generated MCS/Precomputed C simulators.
RUN apt-get update && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
    build-essential \
    gcc \
    g++ \
    gdb \
    clang \
    cmake \
    rsync \
    tar \
    git \
    docker.io \
    wget \
    ca-certificates \
    openssh-server \
    sudo \
    maven \
    python3.11 \
    python-is-python3 \
    python3-pip \
    python3-venv \
    software-properties-common \
    bash-completion \
    uthash-dev \
    valgrind \
    libgmp-dev \
    libmpfr-dev \
    libdsfmt-dev \
    libjsoncpp-dev \
    libgtest-dev \
    libboost-all-dev \
    libtbb-dev \
    libgoogle-glog-dev \
    libgflags-dev \
    libatlas-base-dev \
    libeigen3-dev \
    libsuitesparse-dev \
    zlib1g-dev \
  && apt-get clean && rm -rf /var/lib/apt/lists/*

RUN python -m venv /opt/pyenv && \
    /opt/pyenv/bin/python -m pip install --no-cache-dir -U pip && \
    /opt/pyenv/bin/python -m pip install --no-cache-dir \
      jupyter \
      pandas \
      numpy \
      matplotlib \
      prettytable \
      dash \
      jupyter-dash

RUN mkdir -p /usr/local/ceres && \
    cd /usr/local/ceres && \
    wget http://ceres-solver.org/ceres-solver-2.1.0.tar.gz && \
    tar zxf ceres-solver-2.1.0.tar.gz && \
    mkdir ceres-bin && \
    cd ceres-bin && \
    cmake ../ceres-solver-2.1.0 && \
    make -j"$(nproc)" && \
    make test && \
    make install

COPY --chown=root:root docker.lib/optimathsat-1.7.3-linux-64-bit.tar.gz /tmp/optimathsat.tar.gz
RUN mkdir -p /opt/optimathsat && \
    tar -xzf /tmp/optimathsat.tar.gz -C /opt/optimathsat && \
    cp /opt/optimathsat/optimathsat-1.7.3-linux-64-bit/lib/libmathsat.a /usr/lib/x86_64-linux-gnu/ && \
    cp /opt/optimathsat/optimathsat-1.7.3-linux-64-bit/include/* /usr/include/ && \
    rm -f /tmp/optimathsat.tar.gz

COPY --chown=root:root docker.lib/z3-4.12.2-x64-glibc-2.31 /opt/z3
RUN cp /opt/z3/bin/libz3.so /usr/lib/x86_64-linux-gnu/ && \
    cp /opt/z3/bin/libz3.a /usr/lib/x86_64-linux-gnu/ && \
    cp -r /opt/z3/include/* /usr/include/ && \
    ldconfig

ENV JAVA_HOME=/usr/local/openjdk-21
ENV PATH="/opt/pyenv/bin:$JAVA_HOME/bin:${PATH}"

RUN test -f /usr/include/mpfr.h && \
    test -f /usr/include/dSFMT.h

# Compatibility path for older IntelliJ run configs that still point to Java 11.
RUN mkdir -p /usr/lib/jvm && \
    ln -sfn "${JAVA_HOME}" /usr/lib/jvm/java-11-openjdk-amd64

# Register OVGU certificate for system tools and Java (Maven/JDK TLS)
COPY --chown=root:root sit.ovgu.de.crt /usr/local/share/ca-certificates/sit.ovgu.de.crt
RUN update-ca-certificates && \
    "$JAVA_HOME/bin/keytool" -importcert \
    -file /usr/local/share/ca-certificates/sit.ovgu.de.crt \
    -alias ovgu-internal-ca \
    -keystore "$JAVA_HOME/lib/security/cacerts" \
    -storepass changeit \
    -noprompt

RUN mkdir -p /app
COPY --chown=root:root docker.lib/ /app
RUN mkdir -p /opt/mcs
#COPY --chown=root:root mcscmd/target/mcs.jar /opt/mcs/mcs.jar

# Create user and keep sudo workflow from the new base Dockerfile.
RUN useradd -m user && \
    usermod -aG sudo user && \
    usermod -aG docker user && \
    echo "user ALL=(ALL) NOPASSWD:ALL" >> /etc/sudoers && \
    chown -R user:user /tmp /app /opt/mcs
USER user
WORKDIR /app
