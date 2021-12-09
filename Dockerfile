FROM ubuntu:20.04

RUN apt-get update \
  && DEBIAN_FRONTEND=noninteractive apt-get install -y ssh \
    build-essential \
    gcc \
    g++ \
    gdb \
    clang \
    cmake \
    rsync \
    tar \
    git \
    python \
    python3-pip \
    openjdk-11-jdk \
    libgmp-dev \
    libmpfr-dev \
    libdsfmt-dev \
    libjsoncpp-dev \
    libgtest-dev \
    libboost-all-dev \
    software-properties-common \
    bash-completion \
    uthash-dev \
    maven \
  && apt-get clean

RUN update-alternatives --install /usr/bin/python python /usr/bin/python3.8 1 # works as long as python 3.8 is installed
                                                                              # within the container
RUN python -m pip install -U pip
RUN python -m pip install jupyter


ADD docker.lib/optimathsat-1.7.2-linux-64-bit.tar.gz /optimathsat
RUN cp /optimathsat/optimathsat-1.7.2-linux-64-bit/lib/libmathsat.a /usr/lib
RUN cp /optimathsat/optimathsat-1.7.2-linux-64-bit/include/* /usr/include/

ADD docker.lib/yices-2.6.2-x86_64-pc-linux-gnu-static-gmp.tar.gz /yices
RUN cp /yices/yices-2.6.2/lib/libyices.a /usr/lib
RUN cp /yices/yices-2.6.2/include/* /usr/include/

COPY docker.lib/ /app
RUN cp /app/libz3.so.4.8 /usr/lib
RUN cp /app/libz3.so.4.8.11.0 /usr/lib
#RUN cp /app/libjsoncpp.so /usr/lib
RUN cp /app/libjsoncpp.so.24 /usr/lib

RUN ldconfig

RUN useradd -m user && yes password | passwd user

RUN echo "JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64" >> /etc/environment

RUN rm -f /etc/service/sshd/down

RUN systemctl enable ssh

RUN service ssh start
#ENTRYPOINT service ssh restart && bash && jupyter notebook --allow-root --no-browser --ip=0.0.0.0

#COPY ./mcscmd/target/mcs.jar /tmp

#WORKDIR /app
#ENTRYPOINT ["java","mcs"]