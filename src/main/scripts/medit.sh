#!/bin/bash
exec java -jar -DMEDIT_LOG_LEVEL=WARN /opt/medit/medit-1.5.0.jar $@
