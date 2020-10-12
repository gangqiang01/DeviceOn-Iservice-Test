#!/bin/bash
export PORT=30010
export APPTYPE=m2mlink
#export BSP_IMAGE_SERVER=172.21.73.126/androidbsp
java -jar leshan-mqtt-server-demo/target/leshan-mqtt-server-demo-1.0.0-ADV-jar-with-dependencies.jar
