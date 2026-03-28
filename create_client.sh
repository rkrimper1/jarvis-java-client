#!/bin/sh
#    Proprietary and Confidential
#
#    This source code is the property of:
#
#     Robert Krimper (c) 2026
#
#     https://www.krimper.com
#
#    Author:         Robert Krimper, https://www.linkedin.com/in/robert-krimper
#    Modified by:    
#    Module:         create_client.sh
#    Description:    Creates a zip file of a working gRPC client for Java.
#                    This will be labeled with the current version of jarvis code.
#
#

ZIP_DIR=jarvis-java-client

# Copy all the required files and directories in order to run the Go Client
rm -rf jarvis-client-version_number-java.zip
rm -rf $ZIP_DIR
mkdir -p $ZIP_DIR

# Copy the client README.md
cp client_README.md $ZIP_DIR/README.md

# Copy essential client single files
cp build.gradle $ZIP_DIR/build.gradle
cp gradlew $ZIP_DIR/gradlew
cp gradlew.bat $ZIP_DIR/gradlew.bat
cp settings.gradle $ZIP_DIR/settings.gradle

cp -R .gradle $ZIP_DIR
cp -R build $ZIP_DIR
cp -R gradle $ZIP_DIR
cp -R src $ZIP_DIR

# zip the client up
zip -r jarvis-client-version_number-java.zip jarvis-java-client