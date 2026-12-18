#!/bin/sh
  
set -x

cd src
javac -Xlint -d ../bin */*.java

test $? -eq 0 || exit 1

cd ../bin

jar cf ../common.jar */*.class


# copia la biblioteca común a broker y cliente
cp ../common.jar ../../broker_node/ && cp ../common.jar ../../client_node/
